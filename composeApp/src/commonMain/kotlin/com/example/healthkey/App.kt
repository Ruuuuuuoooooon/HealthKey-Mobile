package com.example.healthkey

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import cafe.adriel.voyager.navigator.CurrentScreen
import cafe.adriel.voyager.navigator.Navigator
import com.example.healthkey.core.i18n.LocalLanguage
import com.example.healthkey.core.theme.HealthKeyTheme
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.auth.login.LoginScreen
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

private const val INACTIVITY_TIMEOUT_MS = 15L * 60L * 1000L
private const val INACTIVITY_CHECK_INTERVAL_MS = 60L * 1000L

@Composable
fun App() {
    val language = remember { mutableStateOf("en") }
    HealthKeyTheme {
        CompositionLocalProvider(LocalLanguage provides language.value) {
            Navigator(LoginScreen()) { navigator ->
                // TimeSource.Monotonic is the KMP-portable equivalent of System.currentTimeMillis() for elapsed-time checks.
                val timeSource = remember { TimeSource.Monotonic }
                var lastInteraction by remember { mutableStateOf(timeSource.markNow()) }

                LaunchedEffect(Unit) {
                    while (true) {
                        delay(INACTIVITY_CHECK_INTERVAL_MS)
                        if (lastInteraction.elapsedNow().inWholeMilliseconds > INACTIVITY_TIMEOUT_MS) {
                            val repo = FirebaseAuthRepository()
                            if (repo.currentUser() != null) {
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
                    CurrentScreen()
                }
            }
        }
    }
}
