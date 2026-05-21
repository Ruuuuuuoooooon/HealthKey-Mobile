package com.example.healthkey.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object UserPreferences {
    private val _darkMode = MutableStateFlow<Boolean?>(null)
    val darkMode: StateFlow<Boolean?> = _darkMode

    fun setDarkMode(enabled: Boolean) {
        _darkMode.value = enabled
        platformPersistDarkMode(enabled)
    }

    fun loadFromPlatform(enabled: Boolean?) {
        _darkMode.value = enabled
    }
}

expect fun platformInitPreferences()
expect fun platformPersistDarkMode(enabled: Boolean)
