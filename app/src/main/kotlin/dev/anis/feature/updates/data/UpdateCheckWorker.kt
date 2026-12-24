package dev.anis.feature.updates.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dev.anis.feature.updates.domain.UpdateRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Looks for a new version once a day and announces it once. It never downloads by itself. */
class UpdateCheckWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params), KoinComponent {

    private val repository: UpdateRepository by inject()
    private val notifier: UpdateNotifier by inject()

    override suspend fun doWork(): Result {
        val release = try {
            repository.check()
        } catch (_: IOException) {
            // After two retries, wait for tomorrow's check.
            return if (runAttemptCount < 2) Result.retry() else Result.success()
        }
        if (release != null && notifier.canNotify() && repository.markAnnounced(release.version)) {
            notifier.show(release.version)
        }
        return Result.success()
    }

    companion object {
        private const val NAME = "update-check"

        /** Safe to call on every start: a check that is already planned keeps its time. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(1, TimeUnit.DAYS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .setRequiresBatteryNotLow(true)
                        .build(),
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
