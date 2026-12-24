package dev.anis.feature.updates.domain

/** A published version of Anis and its APK. [sha256] is the hex digest, when the release has one. */
data class AppRelease(
    val version: AppVersion,
    val apkUrl: String,
    val apkBytes: Long,
    val sha256: String?,
)
