package com.vanta.sharedreality.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vantaPreferences by preferencesDataStore(name = "vanta_preferences")

class VantaPreferences(private val context: Context) {
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val markerWidthKey = intPreferencesKey("marker_width_mm")

    val hapticsEnabled: Flow<Boolean> =
        context.vantaPreferences.data.map { it[hapticsKey] ?: true }

    val markerWidthMillimeters: Flow<Int> =
        context.vantaPreferences.data.map { it[markerWidthKey] ?: 180 }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.vantaPreferences.edit { it[hapticsKey] = enabled }
    }

    suspend fun setMarkerWidthMillimeters(width: Int) {
        require(width in 100..300)
        context.vantaPreferences.edit { it[markerWidthKey] = width }
    }
}
