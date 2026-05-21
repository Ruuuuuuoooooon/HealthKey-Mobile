package com.example.healthkey

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.appLanguage

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val code = newBase.getSharedPreferences("hk_prefs", Context.MODE_PRIVATE)
            .getString("language", "en") ?: "en"
        val lang = AppLanguage.fromCode(code)
        appLanguage = lang
        super.attachBaseContext(LocaleHelper.setLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
