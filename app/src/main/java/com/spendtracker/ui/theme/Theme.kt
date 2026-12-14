package com.spendtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightZincColorScheme: ColorScheme = lightColorScheme(
    primary = ZincPalette.Zinc900,
    onPrimary = ZincPalette.Zinc50,
    primaryContainer = ZincPalette.Zinc100,
    onPrimaryContainer = ZincPalette.Zinc950,
    secondary = ZincPalette.Zinc100,
    onSecondary = ZincPalette.Zinc900,
    secondaryContainer = ZincPalette.Zinc100,
    onSecondaryContainer = ZincPalette.Zinc900,
    tertiary = ZincPalette.Zinc200,
    onTertiary = ZincPalette.Zinc900,
    tertiaryContainer = ZincPalette.Zinc100,
    onTertiaryContainer = ZincPalette.Zinc900,
    background = ZincPalette.Zinc50,
    onBackground = ZincPalette.Zinc950,
    surface = ZincPalette.White,
    onSurface = ZincPalette.Zinc950,
    surfaceVariant = ZincPalette.Zinc100,
    onSurfaceVariant = ZincPalette.Zinc500,
    surfaceTint = Color.Transparent,
    inverseSurface = ZincPalette.Zinc900,
    inverseOnSurface = ZincPalette.Zinc50,
    inversePrimary = ZincPalette.Zinc50,
    outline = ZincPalette.Zinc200,
    outlineVariant = ZincPalette.Zinc200,
    scrim = Color(0x8009090B),
    error = ZincPalette.Zinc900,
    onError = ZincPalette.Zinc50,
    errorContainer = ZincPalette.Zinc100,
    onErrorContainer = ZincPalette.Zinc950,
    surfaceContainerLowest = ZincPalette.White,
    surfaceContainerLow = ZincPalette.White,
    surfaceContainer = ZincPalette.White,
    surfaceContainerHigh = ZincPalette.Zinc100,
    surfaceContainerHighest = ZincPalette.Zinc200,
)

private val DarkZincColorScheme: ColorScheme = darkColorScheme(
    primary = ZincPalette.Zinc50,
    onPrimary = ZincPalette.Zinc950,
    primaryContainer = ZincPalette.Zinc800,
    onPrimaryContainer = ZincPalette.Zinc50,
    secondary = ZincPalette.Zinc800,
    onSecondary = ZincPalette.Zinc50,
    secondaryContainer = ZincPalette.Zinc800,
    onSecondaryContainer = ZincPalette.Zinc50,
    tertiary = ZincPalette.Zinc700,
    onTertiary = ZincPalette.Zinc50,
    tertiaryContainer = ZincPalette.Zinc800,
    onTertiaryContainer = ZincPalette.Zinc50,
    background = ZincPalette.Zinc950,
    onBackground = ZincPalette.Zinc50,
    surface = ZincPalette.Zinc900,
    onSurface = ZincPalette.Zinc50,
    surfaceVariant = ZincPalette.Zinc800,
    onSurfaceVariant = ZincPalette.Zinc400,
    surfaceTint = Color.Transparent,
    inverseSurface = ZincPalette.Zinc50,
    inverseOnSurface = ZincPalette.Zinc950,
    inversePrimary = ZincPalette.Zinc900,
    outline = ZincPalette.Zinc800,
    outlineVariant = ZincPalette.Zinc800,
    scrim = Color(0xB3000000),
    error = ZincPalette.Zinc50,
    onError = ZincPalette.Zinc950,
    errorContainer = ZincPalette.Zinc800,
    onErrorContainer = ZincPalette.Zinc50,
    surfaceContainerLowest = ZincPalette.Zinc950,
    surfaceContainerLow = ZincPalette.Zinc900,
    surfaceContainer = ZincPalette.Zinc900,
    surfaceContainerHigh = ZincPalette.Zinc800,
    surfaceContainerHighest = ZincPalette.Zinc700,
)

val LocalZincColors = staticCompositionLocalOf { LightZincColors }
val LocalZincChartColors = staticCompositionLocalOf { LightZincChartColors }
val LocalZincBudgetColors = staticCompositionLocalOf { LightZincBudgetColors }
val LocalZincTabularTextStyles = staticCompositionLocalOf { DefaultZincTabularTextStyles }

/**
 * Root theme composable implementing the shadcn-inspired Zinc monochrome aesthetic.
 *
 * Dynamic wallpaper colour is intentionally disabled to preserve strict Zinc
 * monochrome chrome in both Light and Dark modes.
 */
@Composable
fun ZincTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkZincColorScheme else LightZincColorScheme
    val zincColors = if (darkTheme) DarkZincColors else LightZincColors
    val chartColors = if (darkTheme) DarkZincChartColors else LightZincChartColors
    val budgetColors = if (darkTheme) DarkZincBudgetColors else LightZincBudgetColors

    CompositionLocalProvider(
        LocalZincColors provides zincColors,
        LocalZincChartColors provides chartColors,
        LocalZincBudgetColors provides budgetColors,
        LocalZincTabularTextStyles provides DefaultZincTabularTextStyles,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = ZincShapes,
            typography = ZincTypography,
            content = content,
        )
    }
}

/**
 * Convenient accessor for Zinc theme tokens inside any composable within [ZincTheme].
 */
object ZincTheme {
    val colors: ZincColors
        @Composable
        @ReadOnlyComposable
        get() = LocalZincColors.current

    val chartColors: ZincChartColors
        @Composable
        @ReadOnlyComposable
        get() = LocalZincChartColors.current

    val budgetColors: ZincBudgetColors
        @Composable
        @ReadOnlyComposable
        get() = LocalZincBudgetColors.current

    val tabularTextStyles: ZincTabularTextStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalZincTabularTextStyles.current

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography
}
