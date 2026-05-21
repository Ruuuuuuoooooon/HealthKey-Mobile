package com.example.healthkey

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.navigator.CurrentScreen
import cafe.adriel.voyager.navigator.Navigator
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.LocalAppLanguage
import com.example.healthkey.core.appLanguage
import com.example.healthkey.core.i18n.LocalLanguage
import com.example.healthkey.core.theme.HealthKeyTheme
import com.example.healthkey.data.UserPreferences
import com.example.healthkey.data.local.OfflineState
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.auth.login.LoginScreen
import com.example.healthkey.presentation.auth.register.RegisterScreen
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

private const val INACTIVITY_TIMEOUT_MS = 15L * 60L * 1000L
private const val INACTIVITY_CHECK_INTERVAL_MS = 60L * 1000L

@Composable
private fun OfflineBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF8D6E00))
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Offline mode — showing cached data",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun App() {
    val darkPref by UserPreferences.darkMode.collectAsState()
    val systemDark = isSystemInDarkTheme()

    LaunchedEffect(Unit) {
        try {
            val user = FirebaseAuthRepository().currentUser()
            user?.language?.takeIf { it.isNotBlank() }?.let { code ->
                appLanguage = AppLanguage.fromCode(code)
            }
        } catch (_: Exception) { }
    }

    HealthKeyTheme(darkTheme = darkPref ?: systemDark) {
        CompositionLocalProvider(
            LocalAppLanguage provides appLanguage,
            LocalLanguage provides appLanguage.code,
        ) {
            Navigator(LoginScreen()) { navigator ->
                // TimeSource.Monotonic is the KMP-portable equivalent of System.currentTimeMillis() for elapsed-time checks.
                val timeSource = remember { TimeSource.Monotonic }
                var lastInteraction by remember { mutableStateOf(timeSource.markNow()) }

                LaunchedEffect(navigator.lastItem) {
                    lastInteraction = timeSource.markNow()
                }

                LaunchedEffect(Unit) {
                    while (true) {
                        delay(INACTIVITY_CHECK_INTERVAL_MS)
                        if (lastInteraction.elapsedNow().inWholeMilliseconds > INACTIVITY_TIMEOUT_MS) {
                            val current = navigator.lastItem
                            val repo = FirebaseAuthRepository()
                            if (current !is LoginScreen && current !is RegisterScreen && repo.currentUser() != null) {
                                repo.signOut()
                                navigator.replaceAll(LoginScreen())
                            }
                            lastInteraction = timeSource.markNow()
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (event.changes.any { it.pressed }) {
                                        lastInteraction = timeSource.markNow()
                                    }
                                }
                            }
                        },
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val isOffline by OfflineState.isOffline.collectAsState()
                        if (isOffline) OfflineBanner()
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) { CurrentScreen() }
                    }
                }
            }
        }
    }
}
