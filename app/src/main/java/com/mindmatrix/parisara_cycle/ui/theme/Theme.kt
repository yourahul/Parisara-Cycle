package com.mindmatrix.parisara_cycle.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ParisaraColorScheme = lightColorScheme(
    primary          = GreenPrimary,
    onPrimary        = SurfaceWhite,
    primaryContainer = GreenContainer,
    onPrimaryContainer = GreenDark,
    secondary        = AccentTeal,
    onSecondary      = SurfaceWhite,
    background       = BackgroundWhite,
    onBackground     = TextDark,
    surface          = SurfaceWhite,
    onSurface        = TextDark,
    onSurfaceVariant = TextGray,
    error            = DangerRed,
    outline          = DividerGray
)

@Composable
fun ParisaraCycleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ParisaraColorScheme,
        content     = content
    )
}