package com.example.collagealert.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RoyalBlue = Color(0xFF1D4ED8)
val NavyBlue = Color(0xFF1E3A8A)
val IceBlue = Color(0xFFEFF6FF)
val SlateBackground = Color(0xFFF8FAFC)
val SlatePrimaryText = Color(0xFF0F172A)
val SlateSecondaryText = Color(0xFF475569)
val ErrorRed = Color(0xFFDC2626)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = IceBlue,
    onPrimaryContainer = NavyBlue,
    secondary = Color(0xFF0EA5E9),
    onSecondary = Color.White,
    background = SlateBackground,
    surface = Color.White,
    onSurface = SlatePrimaryText,
    onSurfaceVariant = SlateSecondaryText,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun CollageAlertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
