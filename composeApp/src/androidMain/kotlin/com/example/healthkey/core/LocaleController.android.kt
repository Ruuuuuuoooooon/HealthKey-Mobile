package com.example.healthkey.core

import android.content.Context
import com.example.healthkey.AppContextHolder

actual fun applyAppLanguage(language: AppLanguage) {
    appLanguage = language
    AppContextHolder.context
        .getSharedPreferences("hk_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("language", language.code)
        .apply()
    AppContextHolder.currentActivity?.recreate()
}
