package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = GymLimeDeep,
    onPrimary = Color.White,
    primaryContainer = GymLimeContainerLight,
    onPrimaryContainer = GymOnLimeContainerLight,
    secondary = GymAmberDeep,
    onSecondary = Color.White,
    secondaryContainer = GymAmberContainerLight,
    onSecondaryContainer = GymOnAmberContainerLight,
    tertiary = GymCoralDeep,
    onTertiary = Color.White,
    tertiaryContainer = GymCoralContainerLight,
    onTertiaryContainer = GymOnCoralContainerLight,
    background = ConcreteBackground,
    onBackground = ConcreteText,
    surface = ConcreteSurface,
    onSurface = ConcreteText,
    surfaceVariant = ConcreteSurfaceVariant,
    onSurfaceVariant = ConcreteTextSecondary,
    outline = ConcreteOutline,
    outlineVariant = ConcreteOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = GymLime,
    onPrimary = CarbonBackground,
    primaryContainer = GymLimeContainer,
    onPrimaryContainer = GymOnLimeContainer,
    secondary = GymAmber,
    onSecondary = GymOnAmberSurface,
    secondaryContainer = GymAmberContainer,
    onSecondaryContainer = GymOnAmberContainer,
    tertiary = GymCoral,
    onTertiary = GymOnCoralSurface,
    tertiaryContainer = GymCoralContainer,
    onTertiaryContainer = GymOnCoralContainer,
    background = CarbonBackground,
    onBackground = CarbonText,
    surface = CarbonSurface,
    onSurface = CarbonText,
    surfaceVariant = CarbonSurfaceVariant,
    onSurfaceVariant = CarbonTextSecondary,
    outline = CarbonOutline,
    outlineVariant = CarbonOutlineVariant
)

@Composable
fun FitCasaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    FitCasaTheme(darkTheme = darkTheme, content = content)
}
