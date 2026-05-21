package com.example.healthkey

import android.app.Application
import com.example.healthkey.data.platformInitPreferences
import com.google.firebase.FirebaseApp

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextHolder.init(this as Application)
        FirebaseApp.initializeApp(this)
        platformInitPreferences()
    }
}
