package dev.anis.feature.updates.domain

/** What is new in [version], as short lines in the app's language. */
data class VersionNotes(val version: AppVersion, val lines: List<String>)

/** The notes after [installed] up to [latest], newest first. */
fun List<VersionNotes>.between(installed: AppVersion, latest: AppVersion): List<VersionNotes> =
    filter { it.version > installed && it.version <= latest }.sortedByDescending { it.version }
