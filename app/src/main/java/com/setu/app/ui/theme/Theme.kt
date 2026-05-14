package com.setu.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// We deliberately do NOT use dynamic color (Material You) — the safety brand
// must be predictable and never blend into a wallpaper-derived palette.

private val LightColors = lightColorScheme(
    primary = BrandRed,
    onPrimary = PureWhite,
    primaryContainer = BrandRedLight,
    onPrimaryContainer = BrandRedDark,

    secondary = BrandTeal,
    onSecondary = PureWhite,
    secondaryContainer = BrandTealLight,
    onSecondaryContainer = BrandTealDark,

    tertiary = Neutral700,
    onTertiary = PureWhite,
    tertiaryContainer = Neutral200,
    onTertiaryContainer = Neutral900,

    background = Neutral50,
    onBackground = Neutral900,

    surface = PureWhite,
    onSurface = Neutral900,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral700,

    outline = Neutral500,
    outlineVariant = Neutral200,

    error = BrandRed,
    onError = PureWhite,
    errorContainer = BrandRedLight,
    onErrorContainer = BrandRedDark,

    inverseSurface = Neutral900,
    inverseOnSurface = Neutral50,
)

private val DarkColors = darkColorScheme(
    // Primary + error stay the saturated brand red in both themes — emergency
    // colour must not shift with wallpaper / dark mode. White on this red is
    // ~6.5:1 (WCAG AAA for large text, AA for body), so onPrimary/onError is
    // safe.
    primary = BrandRed,
    onPrimary = PureWhite,
    primaryContainer = BrandRedDark,
    onPrimaryContainer = BrandRedLight,

    secondary = Color(0xFF5DD9D0),
    onSecondary = Neutral900,
    secondaryContainer = BrandTealDark,
    onSecondaryContainer = BrandTealLight,

    tertiary = Neutral200,
    onTertiary = Neutral900,
    tertiaryContainer = Neutral700,
    onTertiaryContainer = Neutral100,

    background = Neutral950,
    onBackground = Neutral50,

    surface = Neutral900,
    onSurface = Neutral50,
    surfaceVariant = Neutral700,
    onSurfaceVariant = Neutral200,

    outline = Neutral500,
    outlineVariant = Neutral700,

    error = BrandRed,
    onError = PureWhite,
    errorContainer = BrandRedDark,
    onErrorContainer = BrandRedLight,

    inverseSurface = Neutral50,
    inverseOnSurface = Neutral900,
)

@Composable
fun SetuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = SetuTypography,
        content = content,
    )
}
