package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VioletPrimaryDark,
    onPrimary = IndigoDeep,
    primaryContainer = VioletContainerDark,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = CoralAccentDark,
    onSecondary = Color(0xFF431407),
    secondaryContainer = CoralContainerDark,
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = EmeraldMatchDark,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = EmeraldSurfaceDark,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = DarkBackgroundTop,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    error = RoseMismatch,
    onError = Color.White,
    outline = IndigoBorder
)

private val LightColorScheme = lightColorScheme(
    primary = VioletPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = VioletContainerLight,
    onPrimaryContainer = IndigoDeep,
    secondary = CoralAccentLight,
    onSecondary = Color.White,
    secondaryContainer = CoralContainerLight,
    onSecondaryContainer = Color(0xFF7C2D12),
    tertiary = EmeraldMatchLight,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSurfaceLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = LightBackgroundTop,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    error = RoseMismatch,
    onError = Color.White,
    outline = Color(0xFFC7D2FE)
)

@Immutable
data class MemoryMatchExtendedColors(
    val backgroundGradientTop: Color,
    val backgroundGradientBottom: Color,
    val cardBackStart: Color,
    val cardBackEnd: Color,
    val cardFaceBackground: Color,
    val cardMatchedBackground: Color,
    val cardMatchedBorder: Color,
    val cardMismatchBorder: Color,
    val goldHighlight: Color,
    val cyanSpark: Color
)

private val LightExtendedColors = MemoryMatchExtendedColors(
    backgroundGradientTop = LightBackgroundTop,
    backgroundGradientBottom = LightBackgroundBottom,
    cardBackStart = IndigoCardBackStart,
    cardBackEnd = IndigoCardBackEnd,
    cardFaceBackground = Color.White,
    cardMatchedBackground = EmeraldSurfaceLight,
    cardMatchedBorder = EmeraldMatchLight,
    cardMismatchBorder = RoseMismatch,
    goldHighlight = GoldHighlight,
    cyanSpark = CyanSpark
)

private val DarkExtendedColors = MemoryMatchExtendedColors(
    backgroundGradientTop = DarkBackgroundTop,
    backgroundGradientBottom = DarkBackgroundBottom,
    cardBackStart = Color(0xFF4338CA),
    cardBackEnd = Color(0xFF6D28D9),
    cardFaceBackground = Color(0xFFF8FAFC),
    cardMatchedBackground = Color(0xFF065F46),
    cardMatchedBorder = EmeraldMatchDark,
    cardMismatchBorder = RoseMismatch,
    goldHighlight = GoldHighlight,
    cyanSpark = CyanSpark
)

val LocalMemoryMatchColors = staticCompositionLocalOf { LightExtendedColors }

@Composable
fun MemoryMatchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    androidx.compose.runtime.CompositionLocalProvider(
        LocalMemoryMatchColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MemoryMatchTypography,
            content = content
        )
    }
}
