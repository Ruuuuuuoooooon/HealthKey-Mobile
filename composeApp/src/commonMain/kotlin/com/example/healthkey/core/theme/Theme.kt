package com.example.healthkey.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary            = PrimaryGreen,
    onPrimary          = Color.White,
    primaryContainer   = PrimaryGreenContainer,
    onPrimaryContainer = TagGreenText,
    secondary          = AthleteTeal,
    onSecondary        = Color.White,
    secondaryContainer = AthleteTealContainer,
    tertiary           = DoctorBlue,
    onTertiary         = Color.White,
    tertiaryContainer  = DoctorBlueContainer,
    background         = AppSurface,
    onBackground       = OnSurface,
    surface            = Color.White,
    onSurface          = OnSurface,
    surfaceVariant     = CardGreen,
    onSurfaceVariant   = TextSecondary,
    outline            = CardBorder,
    error              = TagRedText,
    onError            = Color.White,
    errorContainer     = TagRedBg,
)

private val DarkColorScheme = darkColorScheme(
    primary            = Color(0xFF7BCFA4),
    onPrimary          = Color(0xFF003920),
    primaryContainer   = Color(0xFF1B4332),
    onPrimaryContainer = Color(0xFFB8EBC9),
    secondary          = Color(0xFF4DD0C5),
    onSecondary        = Color(0xFF003733),
    secondaryContainer = Color(0xFF004F49),
    tertiary           = Color(0xFF8AB4F8),
    onTertiary         = Color(0xFF002D5A),
    tertiaryContainer  = Color(0xFF0D47A1),
    background         = Color(0xFF101418),
    onBackground       = Color(0xFFE6E1E5),
    surface            = Color(0xFF161A1F),
    onSurface          = Color(0xFFE6E1E5),
    surfaceVariant     = Color(0xFF1F252B),
    onSurfaceVariant   = Color(0xFFC4C7CA),
    outline            = Color(0xFF3A4047),
    error              = Color(0xFFFFB4AB),
    onError            = Color(0xFF690005),
    errorContainer     = Color(0xFF93000A),
)

@Composable
fun HealthKeyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography  = AppTypography,
        shapes      = AppShapes,
        content     = content,
    )
}
