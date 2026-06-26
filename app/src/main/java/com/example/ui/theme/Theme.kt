package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MedicalPrimary,
    onPrimary = Color.White,
    primaryContainer = MedicalLightBlue,
    onPrimaryContainer = MedicalTertiary,
    secondary = MedicalSecondary,
    onSecondary = Color.White,
    tertiary = MedicalTertiary,
    onTertiary = Color.White,
    background = MedicalBackground,
    onBackground = MedicalOnSurface,
    surface = MedicalSurface,
    onSurface = MedicalOnSurface,
    error = MedicalEmergency,
    onError = Color.White,
    outline = MedicalGrayBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = MedicalPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0D324D),
    onPrimaryContainer = MedicalLightBlue,
    secondary = MedicalSecondary,
    onSecondary = Color.White,
    tertiary = MedicalLightBlue,
    onTertiary = Color(0xFF0E1A24),
    background = Color(0xFF121B22),
    onBackground = Color(0xFFE3F2FD),
    surface = Color(0xFF1B2730),
    onSurface = Color(0xFFE3F2FD),
    error = MedicalEmergency,
    onError = Color.White,
    outline = Color(0xFF2C3E50)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
