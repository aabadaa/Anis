package dev.anis.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/** The one preferences file for counts, tasbih and settings. The name is kept from 0.1 so saved data carries over. */
val Context.anisDataStore: DataStore<Preferences> by preferencesDataStore(name = "adhkar_progress")
