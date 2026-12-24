package dev.anis.feature.updates.presentation

import dev.anis.feature.updates.domain.AppVersion

data class UpdateState(
    val installed: AppVersion,
    val step: UpdateStep = UpdateStep.Checking,
)

sealed interface UpdateStep {
    data object Checking : UpdateStep
    data object UpToDate : UpdateStep
    data class Available(val version: AppVersion) : UpdateStep

    /** The person must first allow Anis to install apps, in the watch's settings. */
    data class NeedsPermission(val version: AppVersion) : UpdateStep
    data class Downloading(val version: AppVersion, val progress: Float) : UpdateStep

    /** Handed to the system, which closes Anis when it is done. */
    data object Installing : UpdateStep
    data object CheckFailed : UpdateStep
    data class InstallFailed(val version: AppVersion) : UpdateStep
}
