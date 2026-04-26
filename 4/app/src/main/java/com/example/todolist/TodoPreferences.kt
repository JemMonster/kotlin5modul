package com.example.todolist

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val KEY_JSON_IMPORTED = booleanPreferencesKey("json_imported")
        private val KEY_USE_COMPLETED_COLOR = booleanPreferencesKey("use_completed_color")
        private val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val isJsonImported: Flow<Boolean> =
        dataStore.data.map { it[KEY_JSON_IMPORTED] ?: false }

    val useCompletedColor: Flow<Boolean> =
        dataStore.data.map { it[KEY_USE_COMPLETED_COLOR] ?: true }

    val darkTheme: Flow<Boolean> =
        dataStore.data.map { it[KEY_DARK_THEME] ?: false }

    suspend fun markJsonImported() {
        dataStore.edit { it[KEY_JSON_IMPORTED] = true }
    }

    suspend fun setUseCompletedColor(value: Boolean) {
        dataStore.edit { it[KEY_USE_COMPLETED_COLOR] = value }
    }

    suspend fun setDarkTheme(value: Boolean) {
        dataStore.edit { it[KEY_DARK_THEME] = value }
    }
}
