package dev.anis.feature.updates.presentation

import dev.anis.feature.updates.domain.AppVersion
import dev.anis.feature.updates.domain.VersionNotes

data class UpdateState(
    val installed: AppVersion,
    val step: UpdateStep = UpdateStep.Checking,
    /** What is new in each version after the installed one; empty until it is read. */
    val whatsNew: List<VersionNotes> = emptyList(),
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
