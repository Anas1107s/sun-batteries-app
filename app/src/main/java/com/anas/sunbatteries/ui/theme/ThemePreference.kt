package com.anas.sunbatteries.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppTheme { LIGHT, DARK, SYSTEM }

object ThemePreference {
    private const val PREFS_NAME = "sunbatteries_prefs"
    private const val KEY_THEME   = "app_theme"

    var current by mutableStateOf(AppTheme.SYSTEM)
        private set

    fun load(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        current = AppTheme.valueOf(prefs.getString(KEY_THEME, AppTheme.SYSTEM.name)!!)
    }

    fun save(context: Context, theme: AppTheme) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, theme.name).apply()
        current = theme
    }
}
