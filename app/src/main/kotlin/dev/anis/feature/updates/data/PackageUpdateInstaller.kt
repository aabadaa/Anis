package dev.anis.feature.updates.data

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import dev.anis.feature.updates.domain.AppRelease
import dev.anis.feature.updates.domain.UpdateInstaller
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.security.MessageDigest

/**
 * Installs through Android's PackageInstaller. Android itself refuses an APK that is not signed with
 * the key of the installed Anis, or that is older. [InstallStatusReceiver] gets the outcome.
 */
class PackageUpdateInstaller(private val context: Context) : UpdateInstaller {

    override val failures = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override fun isAllowed(): Boolean = context.packageManager.canRequestPackageInstalls()

    override suspend fun install(release: AppRelease, onProgress: (Float) -> Unit) = withContext(Dispatchers.IO) {
        val apk = File(context.cacheDir, "update.apk")
        try {
            download(release, apk, onProgress)
            commit(apk)
        } finally {
            apk.delete()
        }
    }

    internal fun onFailed() {
        failures.tryEmit(Unit)
    }

    private suspend fun download(release: AppRelease, target: File, onProgress: (Float) -> Unit) =
        withContext(Dispatchers.IO) {
            val digest = MessageDigest.getInstance("SHA-256")
            var done = 0L
            val connection = openGitHub(release.apkUrl)
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("GitHub answered ${connection.responseCode}")
                }
                connection.inputStream.use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            done += read
                            onProgress((done.toFloat() / release.apkBytes).coerceIn(0f, 1f))
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }
            if (done != release.apkBytes) throw IOException("The download is incomplete")
            val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
            if (release.sha256 != null && !release.sha256.equals(sha256, ignoreCase = true)) {
                throw IOException("The download does not match the release")
            }
        }

    private fun commit(apk: File) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(apk.length())
            // An app may update itself without a second question; Android still asks when it wants to.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }
        val id = installer.createSession(params)
        try {
            installer.openSession(id).use { session ->
                session.openWrite("anis.apk", 0, apk.length()).use { output ->
                    apk.inputStream().use { it.copyTo(output) }
                    session.fsync(output)
                }
                session.commit(statusIntent(id).intentSender)
            }
        } catch (e: Exception) {
            runCatching { installer.abandonSession(id) }
            throw if (e is IOException) e else IOException("The update could not be handed over", e)
        }
    }

    /** Mutable, because the system adds the status to it. The intent names its receiver, so only Anis gets it. */
    private fun statusIntent(id: Int): PendingIntent {
        val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        return PendingIntent.getBroadcast(
            context,
            id,
            Intent(context, InstallStatusReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or mutable,
        )
    }
}
