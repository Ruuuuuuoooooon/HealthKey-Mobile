package com.example.healthkey.core.navigation

import androidx.compose.runtime.Composable
import cafe.adriel.voyager.navigator.Navigator
import com.example.healthkey.presentation.auth.login.LoginScreen

// Navigation root. Every Voyager Screen is defined in its own presentation package.
// Auth        → presentation/auth/login/   | presentation/auth/register/
// Farmer      → presentation/farmer/home/  | presentation/farmer/earth2/
// Doctor      → presentation/doctor/home/  | presentation/doctor/chat/
// Consumer    → presentation/consumer/home/| presentation/consumer/nutriguide/
// Athlete     → presentation/athlete/home/ | presentation/athlete/
// Shared      → presentation/shared/       | presentation/shared/medical/

@Composable
fun AppNavigation() {
    Navigator(screen = LoginScreen())
}
