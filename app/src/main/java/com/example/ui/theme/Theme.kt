package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ConservatoryLightColorScheme = lightColorScheme(
    primary = CastilianBurgundy,
    onPrimary = Color.White,
    primaryContainer = CastilianBurgundySoft,
    onPrimaryContainer = CastilianBurgundyDeep,
    secondary = BurnishedBrass,
    onSecondary = Color.White,
    secondaryContainer = BurnishedBrassSoft,
    onSecondaryContainer = Color(0xFF4A3306),
    tertiary = ConservatorySlate,
    onTertiary = Color.White,
    tertiaryContainer = ConservatorySlateSoft,
    onTertiaryContainer = Color(0xFF102E2A),
    background = ParchmentCanvas,
    onBackground = InkPrimary,
    surface = ParchmentPaper,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentSubtle,
    onSurfaceVariant = InkSecondary,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant
)

private val ConservatoryDarkColorScheme = darkColorScheme(
    primary = BurgundyLightAccent,
    onPrimary = Color(0xFF4B0C21),
    primaryContainer = CastilianBurgundyContainerDark,
    onPrimaryContainer = CastilianBurgundySoft,
    secondary = BurnishedBrassBright,
    onSecondary = Color(0xFF332304),
    secondaryContainer = BurnishedBrassContainerDark,
    onSecondaryContainer = BurnishedBrassSoft,
    tertiary = ConservatorySlateLight,
    onTertiary = Color(0xFF0A2A25),
    tertiaryContainer = Color(0xFF183631),
    onTertiaryContainer = ConservatorySlateSoft,
    background = ConcertHallBg,
    onBackground = IvoryText,
    surface = ConcertHallSurface,
    onSurface = IvoryText,
    surfaceVariant = ConcertHallSurfaceHigh,
    onSurfaceVariant = IvoryTextMuted,
    outline = ConcertHallOutline,
    outlineVariant = Color(0xFF342B28)
)

val ConservatoryShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SolfeoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ConservatoryDarkColorScheme else ConservatoryLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ConservatoryShapes,
        content = content
    )
}
