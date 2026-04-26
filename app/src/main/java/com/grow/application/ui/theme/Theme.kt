package com.grow.application.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary              = LeafGreen40,
    onPrimary            = NeutralCream,
    primaryContainer     = LeafGreen90,
    onPrimaryContainer   = LeafGreen10,
    secondary            = SageGreen40,
    onSecondary          = NeutralCream,
    secondaryContainer   = SageGreen90,
    onSecondaryContainer = SageGreen30,
    tertiary             = Terracotta40,
    onTertiary           = NeutralCream,
    tertiaryContainer    = Terracotta90,
    onTertiaryContainer  = Terracotta30,
    background           = NeutralCream,
    onBackground         = NeutralDark10,
    surface              = NeutralWarm95,
    onSurface            = NeutralDark10,
    surfaceVariant       = NeutralWarm90,
    onSurfaceVariant     = NeutralWarm30,
    surfaceTint          = LeafGreen40,
    outline              = OutlineMid,
    outlineVariant       = OutlineLight,
    error                = ErrorRed40,
    onError              = NeutralCream,
    errorContainer       = ErrorRed90,
    onErrorContainer     = ErrorRed40,
    scrim                = NeutralDark10,
)

private val DarkColorScheme = darkColorScheme(
    primary              = LeafGreen80,
    onPrimary            = LeafGreen20,
    primaryContainer     = LeafGreen30,
    onPrimaryContainer   = LeafGreen90,
    secondary            = SageGreen80,
    onSecondary          = SageGreen30,
    secondaryContainer   = SageGreen30,
    onSecondaryContainer = SageGreen80,
    tertiary             = Terracotta80,
    onTertiary           = Terracotta30,
    tertiaryContainer    = Terracotta30,
    onTertiaryContainer  = Terracotta90,
    background           = NeutralDark15,
    onBackground         = NeutralWarm90,
    surface              = NeutralDark20,
    onSurface            = NeutralWarm90,
    surfaceVariant       = NeutralDark25,
    onSurfaceVariant     = OutlineLight,
    surfaceTint          = LeafGreen80,
    outline              = OutlineDark,
    outlineVariant       = NeutralDark25,
    error                = ErrorRed80,
    onError              = LeafGreen10,
    errorContainer       = ErrorRed40,
    onErrorContainer     = ErrorRed90,
    scrim                = NeutralDark10,
)

@Composable
fun GrowAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = AppTypography,
        shapes      = AppShapes,
        content     = content
    )
}
