package com.tajapp.nativeapp.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "taj_prefs")

data class AppSettings(val paletteIndex: Int = 0, val followSystem: Boolean = false)

class AppPrefs(private val context: Context) {
    private val palette = intPreferencesKey("palette")
    private val follow = booleanPreferencesKey("follow_system")

    val settings: Flow<AppSettings> = context.dataStore.data.map {
        AppSettings(it[palette] ?: 0, it[follow] ?: false)
    }

    suspend fun setPalette(index: Int) { context.dataStore.edit { it[palette] = index } }
    suspend fun setFollowSystem(value: Boolean) { context.dataStore.edit { it[follow] = value } }
}
