package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FarePulseLightColorScheme = lightColorScheme(
    primary = SageGreenPrimary,
    onPrimary = CharcoalPill,
    primaryContainer = SoftSageSurface,
    onPrimaryContainer = CharcoalPill,
    secondary = CharcoalPill,
    onSecondary = Color.White,
    secondaryContainer = SoftSageSurface,
    onSecondaryContainer = CharcoalPill,
    tertiary = TealDistanceBar,
    onTertiary = CharcoalPill,
    error = CoralDecline,
    onError = Color.White,
    background = CreamMintBg,
    onBackground = TextPrimary,
    surface = PureWhiteSurface,
    onSurface = TextPrimary,
    surfaceVariant = SoftSageSurface,
    onSurfaceVariant = TextSecondary,
    outline = SageOutline
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FarePulseLightColorScheme,
        typography = Typography,
        content = content
    )
}
