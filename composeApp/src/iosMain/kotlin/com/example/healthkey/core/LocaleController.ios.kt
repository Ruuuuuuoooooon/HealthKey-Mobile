package com.example.healthkey.core

import platform.Foundation.NSUserDefaults

actual fun applyAppLanguage(language: AppLanguage) {
    appLanguage = language
    NSUserDefaults.standardUserDefaults.setObject(language.code, forKey = "language")
}
