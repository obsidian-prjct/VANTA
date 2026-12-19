package com.vanta.sharedreality.data
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
private val Context.vantaStore by preferencesDataStore(name="vanta_preferences")
class VantaPreferences(private val context:Context) {
 private val haptics=booleanPreferencesKey("haptics_enabled")
 val hapticsEnabled=context.vantaStore.data.map{it[haptics]?:true}
 suspend fun setHaptics(enabled:Boolean){context.vantaStore.edit{it[haptics]=enabled}}
}