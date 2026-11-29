package com.nigutu.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.nigutu.app.domain.repository.ThemeMode

private val DarkColors = darkColorScheme(
    primary = NigutuViolet,
    onPrimary = NigutuBlack,
    primaryContainer = NigutuVioletDeep,
    onPrimaryContainer = NigutuOnDark,
    secondary = NigutuMint,
    onSecondary = NigutuBlack,
    background = NigutuBlack,
    onBackground = NigutuOnDark,
    surface = NigutuCharcoal,
    onSurface = NigutuOnDark,
    surfaceVariant = NigutuCharcoalElevated,
    onSurfaceVariant = NigutuMuted,
    outline = NigutuOutlineDark,
    error = androidx.compose.ui.graphics.Color(0xFFFF6B6B),
)

private val Color_AccentSoft = androidx.compose.ui.graphics.Color(0xFFE6DEFF)
private val Color_LightSurface = androidx.compose.ui.graphics.Color(0xFFF1EEFA)
private val Color_LightMuted = androidx.compose.ui.graphics.Color(0xFF5D5A68)

private val LightColors = lightColorScheme(
    primary = NigutuIndigo,
    onPrimary = NigutuPaperElevated,
    primaryContainer = Color_AccentSoft,
    onPrimaryContainer = NigutuOnLight,
    secondary = NigutuTeal,
    onSecondary = NigutuPaperElevated,
    background = NigutuPaper,
    onBackground = NigutuOnLight,
    surface = NigutuPaperElevated,
    onSurface = NigutuOnLight,
    surfaceVariant = Color_LightSurface,
    onSurfaceVariant = Color_LightMuted,
    outline = NigutuOutlineLight,
    error = androidx.compose.ui.graphics.Color(0xFFB3261E),
)

private val NigutuTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        letterSpacing = 0.4.sp,
    ),
)

private val NigutuShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun NigutuTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        val context = LocalContext.current
        SideEffect {
            (context as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NigutuTypography,
        shapes = NigutuShapes,
        content = content,
    )
}
