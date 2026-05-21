package com.example.healthkey.data

actual fun platformInitPreferences() {
    UserPreferences.loadFromPlatform(null)
}

actual fun platformPersistDarkMode(enabled: Boolean) {
    // no-op on iOS for now
}
