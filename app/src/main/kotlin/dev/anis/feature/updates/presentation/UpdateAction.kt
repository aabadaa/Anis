package dev.anis.feature.updates.presentation

sealed interface UpdateAction {
    data object OnCheck : UpdateAction
    data object OnInstall : UpdateAction

    /** Back on the screen, perhaps from the watch's settings. */
    data object OnResume : UpdateAction

    /** This watch has no screen to allow installs; let the system ask by itself. */
    data object OnNoPermissionScreen : UpdateAction
}
