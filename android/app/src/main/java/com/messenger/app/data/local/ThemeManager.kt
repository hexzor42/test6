package com.messenger.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "caducei_prefs")

class ThemeManager(private val context: Context) {
    private val keyDark = booleanPreferencesKey("dark_theme")

    val darkFlow: Flow<Boolean> = context.dataStore.data.map { it[keyDark] ?: false }

    suspend fun setDark(enabled: Boolean) {
        context.dataStore.edit { it[keyDark] = enabled }
    }
}
