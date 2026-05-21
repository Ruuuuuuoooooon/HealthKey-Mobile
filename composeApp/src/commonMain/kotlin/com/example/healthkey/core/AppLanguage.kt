package com.example.healthkey.core

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppLanguage(
    val code: String,
    val localeLanguage: String,
    val localeRegion: String,
    val displayName: String,
) {
    ENGLISH("en", "en", "", "English"),
    FRENCH("fr", "fr", "", "Français"),
    ARABIC("ar", "ar", "", "العربية"),
    TUNISIAN("tn", "ar", "TN", "Tounsi");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code == code } ?: ENGLISH
    }
}

var appLanguage by mutableStateOf(AppLanguage.ENGLISH)

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }
