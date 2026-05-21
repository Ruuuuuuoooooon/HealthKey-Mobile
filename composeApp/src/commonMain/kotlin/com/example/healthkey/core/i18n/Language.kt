package com.example.healthkey.core.i18n

import androidx.compose.runtime.compositionLocalOf

val LocalLanguage = compositionLocalOf { "en" }

object Greetings {
    fun goodMorning(lang: String, name: String): String = when (lang) {
        "fr" -> "Bonjour, $name"
        "ar" -> "صباح الخير، $name"
        "tn" -> "Sbeh el khir, $name"
        else -> "Good morning, $name"
    }

    fun hello(lang: String, name: String): String = when (lang) {
        "fr" -> "Bonjour, $name!"
        "ar" -> "مرحباً، $name!"
        "tn" -> "Aaslema, $name!"
        else -> "Hello, $name!"
    }

    fun readyToPerform(lang: String, name: String): String = when (lang) {
        "fr" -> "Prêt à performer, $name?"
        "ar" -> "هل أنت مستعد للأداء، $name؟"
        "tn" -> "Mosta3ed lel performance, $name?"
        else -> "Ready to perform, $name?"
    }
}
