package dev.anis.core.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<Settings>

    suspend fun setHaptics(enabled: Boolean)

    suspend fun setAutoAdvance(enabled: Boolean)
}
