package com.umrahcalc.pro.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val UmrahCalcLightColors: ColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = PrimaryLight.copy(alpha = 0.22f),
    onPrimaryContainer = TextPrimary,
    secondary = SecondaryGold,
    onSecondary = TextPrimary,
    secondaryContainer = SecondaryGold.copy(alpha = 0.22f),
    onSecondaryContainer = TextPrimary,
    background = BackgroundGray,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundGray,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    error = ErrorRed,
    onError = SurfaceWhite
)

private val UmrahCalcDarkColors: ColorScheme = darkColorScheme(
    primary = PrimaryLight,
    onPrimary = SurfaceWhite,
    secondary = SecondaryGold,
    onSecondary = TextPrimary,
    background = PrimaryDark,
    onBackground = SurfaceWhite,
    surface = PrimaryGreen,
    onSurface = SurfaceWhite,
    surfaceVariant = PrimaryLight,
    onSurfaceVariant = SurfaceWhite.copy(alpha = 0.8f),
    outline = BorderLight,
    error = ErrorRed,
    onError = SurfaceWhite
)

@Composable
fun UmrahCalcTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) UmrahCalcDarkColors else UmrahCalcLightColors,
        typography = Typography(),
        content = content
    )
}
