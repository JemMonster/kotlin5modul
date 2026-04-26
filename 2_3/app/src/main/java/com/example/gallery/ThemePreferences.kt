package com.example.gallery

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _darkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK_THEME, false))
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    fun toggleTheme() {
        val newValue = !_darkTheme.value
        prefs.edit().putBoolean(KEY_DARK_THEME, newValue).apply()
        _darkTheme.value = newValue
    }

    companion object {
        private const val PREFS_NAME = "gallery_theme_prefs"
        private const val KEY_DARK_THEME = "dark_theme"
    }
}

