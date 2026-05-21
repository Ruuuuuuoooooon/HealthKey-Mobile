package com.example.healthkey.data

import android.content.Context
import com.example.healthkey.AppContextHolder

private const val PREFS = "healthkey_prefs"
private const val KEY_DARK_MODE = "dark_mode"

actual fun platformInitPreferences() {
    val prefs = AppContextHolder.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val value = if (prefs.contains(KEY_DARK_MODE)) prefs.getBoolean(KEY_DARK_MODE, false) else null
    UserPreferences.loadFromPlatform(value)
}

actual fun platformPersistDarkMode(enabled: Boolean) {
    AppContextHolder.context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_DARK_MODE, enabled)
        .apply()
}
