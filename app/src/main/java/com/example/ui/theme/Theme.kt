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

private val LightColorScheme =
  lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaWash,
    onPrimaryContainer = TerracottaDeepInk,
    secondary = WarmAmberAccent,
    onSecondary = Color.White,
    secondaryContainer = SoftLinenSurface,
    onSecondaryContainer = EspressoInk,
    tertiary = MutedSepia,
    onTertiary = Color.White,
    background = CreamPaper,
    onBackground = EspressoInk,
    surface = IvoryCard,
    onSurface = EspressoInk,
    surfaceVariant = SoftLinenSurface,
    onSurfaceVariant = MutedSepia,
    outline = MutedSepia,
    outlineVariant = SandHairline,
    error = SoftErrorLight,
    onError = Color.White,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = CoralTerracotta,
    onPrimary = DarkInkOnAccent,
    primaryContainer = SmokedTerracottaWash,
    onPrimaryContainer = WarmPeachText,
    secondary = AmberGlowAccent,
    onSecondary = DarkInkOnAccent,
    secondaryContainer = DeepUmberSurface,
    onSecondaryContainer = WarmLinenText,
    tertiary = MutedStoneText,
    onTertiary = CharcoalInkwell,
    background = CharcoalInkwell,
    onBackground = WarmLinenText,
    surface = DarkWalnutCard,
    onSurface = WarmLinenText,
    surfaceVariant = DeepUmberSurface,
    onSurfaceVariant = MutedStoneText,
    outline = MutedStoneText,
    outlineVariant = UmberHairline,
    error = SoftErrorDark,
    onError = CharcoalInkwell,
  )

val DailyQuotesShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun DailyQuotesTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = DailyQuotesShapes,
    content = content,
  )
}
