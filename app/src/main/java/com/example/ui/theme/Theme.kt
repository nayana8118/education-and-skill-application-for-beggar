package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SakshamLightColors = lightColorScheme(
    primary = SakshamBlue,
    onPrimary = SakshamWhite,
    primaryContainer = SakshamBlueContainer,
    onPrimaryContainer = SakshamOnBlueContainer,
    secondary = SakshamGreen,
    onSecondary = SakshamWhite,
    secondaryContainer = SakshamGreenContainer,
    onSecondaryContainer = SakshamOnGreenContainer,
    tertiary = SakshamAmber,
    onTertiary = SakshamWhite,
    tertiaryContainer = SakshamAmberContainer,
    onTertiaryContainer = SakshamOnAmberContainer,
    background = SakshamBackground,
    onBackground = SakshamTextPrimary,
    surface = SakshamWhite,
    onSurface = SakshamTextPrimary,
    surfaceVariant = SakshamSurfaceVariant,
    onSurfaceVariant = SakshamTextSecondary,
    outline = SakshamOutline,
    error = SakshamError,
    onError = SakshamWhite,
    errorContainer = SakshamErrorContainer,
    onErrorContainer = SakshamError
)

private val SakshamHighContrastLightColors = lightColorScheme(
    primary = Color(0xFF003C8F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0E4FF),
    onPrimaryContainer = Color(0xFF001A41),
    secondary = Color(0xFF005005),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8E6C9),
    onSecondaryContainer = Color(0xFF002204),
    tertiary = Color(0xFFBF360C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE0B2),
    onTertiaryContainer = Color(0xFF3E1000),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = Color(0xFF1A1A1A),
    outline = Color(0xFF37474F),
    error = Color(0xFFB71C1C),
    onError = Color.White,
    errorContainer = Color(0xFFFFCDD2),
    onErrorContainer = Color(0xFF5F0000)
)

private val SakshamDarkColors = darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = Color(0xFF002F6C),
    primaryContainer = Color(0xFF0D47A1),
    onPrimaryContainer = Color(0xFFE3F2FD),
    secondary = DarkGreenSecondary,
    onSecondary = Color(0xFF00390A),
    secondaryContainer = Color(0xFF1B5E20),
    onSecondaryContainer = Color(0xFFE8F5E9),
    tertiary = DarkAmberTertiary,
    onTertiary = Color(0xFF4A2500),
    tertiaryContainer = Color(0xFF7A3800),
    onTertiaryContainer = Color(0xFFFFF3E0),
    background = DarkBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF64748B),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF690005)
)

val SakshamShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SakshamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        highContrast && !darkTheme -> SakshamHighContrastLightColors
        darkTheme -> SakshamDarkColors
        else -> SakshamLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = sakshamTypography(fontScale),
        shapes = SakshamShapes,
        content = content
    )
}
