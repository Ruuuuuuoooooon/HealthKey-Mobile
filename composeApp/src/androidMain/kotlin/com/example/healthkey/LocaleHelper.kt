package com.example.healthkey

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import com.example.healthkey.core.AppLanguage
import java.util.Locale

private fun AppLanguage.toLocale(): Locale =
    if (localeRegion.isEmpty()) Locale(localeLanguage)
    else Locale(localeLanguage, localeRegion)

object LocaleHelper {
    fun setLocale(context: Context, language: AppLanguage): Context {
        val locale = language.toLocale()
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun restartActivity(activity: Activity) {
        activity.recreate()
    }
}
