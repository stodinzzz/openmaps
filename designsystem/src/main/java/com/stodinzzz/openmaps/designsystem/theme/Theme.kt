package com.stodinzzz.openmaps.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Palette M3 custom (baseline « blue », proche de l'esprit Material 3 de
 * m3.material.io) avec des tokens surface/onSurface bien contrastés pour la
 * lisibilité des overlays sur la carte.
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF001B3F),
    secondary = Color(0xFF415F90),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8E2F9),
    onSecondaryContainer = Color(0xFF001B3F),
    surface = Color(0xFFF8FAFF),
    onSurface = Color(0xFF1A1C20),
    surfaceContainerLow = Color(0xFFF2F5FB),
    surfaceContainerHighest = Color(0xFFE0E2EA),
    outline = Color(0xFF74777F),
    onSurfaceVariant = Color(0xFF44474E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF002F65),
    primaryContainer = Color(0xFF00468F),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFFBCC7E4),
    onSecondary = Color(0xFF0A305F),
    secondaryContainer = Color(0xFF284777),
    onSecondaryContainer = Color(0xFFD8E2F9),
    surface = Color(0xFF101418),
    onSurface = Color(0xFFE2E2E9),
    surfaceContainerLow = Color(0xFF191D23),
    surfaceContainerHighest = Color(0xFF2B2F36),
    outline = Color(0xFF8E9099),
    onSurfaceVariant = Color(0xFFC2C7CE)
)

@Composable
fun OpenMapsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}
