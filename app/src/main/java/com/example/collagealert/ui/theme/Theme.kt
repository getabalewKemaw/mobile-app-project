package com.example.collagealert.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.collagealert.R

val RoyalBlue = Color(0xFF1D4ED8)
val NavyBlue = Color(0xFF1E3A8A)
val ElectricSky = Color(0xFF0EA5E9)
val IceBlue = Color(0xFFEFF6FF)
val SoftIce = Color(0xFFF0F7FF)
val SlateBackground = Color(0xFFF8FAFC)
val SlateSurfaceVariant = Color(0xFFF1F5F9)
val SlateBorder = Color(0xFFE2E8F0)
val SlatePrimaryText = Color(0xFF0F172A)
val SlateSecondaryText = Color(0xFF475569)
val SlateMutedText = Color(0xFF64748B)
val EmeraldSuccess = Color(0xFF059669)
val EmeraldBg = Color(0xFFECFDF5)
val AmberWarning = Color(0xFFD97706)
val AmberBg = Color(0xFFFFFBEB)
val ErrorRed = Color(0xFFDC2626)
val ErrorBg = Color(0xFFFEF2F2)

val LexendFontFamily = FontFamily(
    Font(R.font.lexend_regular, FontWeight.Normal),
    Font(R.font.lexend_medium, FontWeight.Medium),
    Font(R.font.lexend_semibold, FontWeight.SemiBold),
    Font(R.font.lexend_bold, FontWeight.Bold),
    Font(R.font.lexend_extrabold, FontWeight.ExtraBold),
    Font(R.font.lexend_extrabold, FontWeight.Black)
)

val CollageAlertTypography = Typography(
    displayLarge = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp),
    titleLarge = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = LexendFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, lineHeight = 14.sp)
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = IceBlue,
    onPrimaryContainer = NavyBlue,
    secondary = ElectricSky,
    onSecondary = Color.White,
    background = SlateBackground,
    surface = Color.White,
    surfaceVariant = SlateSurfaceVariant,
    onSurface = SlatePrimaryText,
    onSurfaceVariant = SlateSecondaryText,
    outline = SlateBorder,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun CollageAlertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = CollageAlertTypography,
        content = content
    )
}
