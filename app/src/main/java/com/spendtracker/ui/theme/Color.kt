package com.spendtracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Raw shadcn/ui-inspired Zinc monochrome palette primitives.
 */
object ZincPalette {
    val White = Color(0xFFFFFFFF)
    val Zinc50 = Color(0xFFFAFAFA)
    val Zinc100 = Color(0xFFF4F4F5)
    val Zinc200 = Color(0xFFE4E4E7)
    val Zinc300 = Color(0xFFD4D4D8)
    val Zinc400 = Color(0xFFA1A1AA)
    val Zinc500 = Color(0xFF71717A)
    val Zinc600 = Color(0xFF52525B)
    val Zinc700 = Color(0xFF3F3F46)
    val Zinc800 = Color(0xFF27272A)
    val Zinc900 = Color(0xFF18181B)
    val Zinc950 = Color(0xFF09090B)
}

/**
 * Semantic Zinc monochrome UI chrome tokens for Light and Dark modes.
 *
 * Saturated accent colours are intentionally excluded here and strictly reserved
 * for Compose Canvas charts, category dots, and budget progress indicators
 * ([ZincChartColors] and [ZincBudgetColors]).
 */
@Immutable
data class ZincColors(
    val background: Color,
    val surface: Color,
    val primaryText: Color,
    val mutedText: Color,
    val border: Color,
    val chipSelectedContainer: Color,
    val chipSelectedContent: Color,
    val chipUnselectedContainer: Color,
    val chipUnselectedContent: Color,
    val chipUnselectedBorder: Color,
    val isDark: Boolean,
)

val LightZincColors = ZincColors(
    background = ZincPalette.Zinc50,             // #FAFAFA
    surface = ZincPalette.White,                 // #FFFFFF
    primaryText = ZincPalette.Zinc950,           // #09090B
    mutedText = ZincPalette.Zinc500,             // #71717A
    border = ZincPalette.Zinc200,                // #E4E4E7
    chipSelectedContainer = ZincPalette.Zinc900, // #18181B
    chipSelectedContent = ZincPalette.Zinc50,    // #FAFAFA
    chipUnselectedContainer = ZincPalette.White, // #FFFFFF
    chipUnselectedContent = ZincPalette.Zinc950, // #09090B
    chipUnselectedBorder = ZincPalette.Zinc200,  // #E4E4E7
    isDark = false,
)

val DarkZincColors = ZincColors(
    background = ZincPalette.Zinc950,             // #09090B
    surface = ZincPalette.Zinc900,                // #18181B
    primaryText = ZincPalette.Zinc50,             // #FAFAFA
    mutedText = ZincPalette.Zinc400,              // #A1A1AA
    border = ZincPalette.Zinc800,                 // #27272A
    chipSelectedContainer = ZincPalette.Zinc50,   // #FAFAFA
    chipSelectedContent = ZincPalette.Zinc950,    // #09090B
    chipUnselectedContainer = ZincPalette.Zinc900,// #18181B
    chipUnselectedContent = ZincPalette.Zinc50,   // #FAFAFA
    chipUnselectedBorder = ZincPalette.Zinc800,   // #27272A
    isDark = true,
)

/**
 * Saturated category accent colours reserved strictly for Compose Canvas
 * donut chart slices and category indicator dots.
 */
@Immutable
data class ZincChartColors(
    val food: Color,
    val groceries: Color,
    val transport: Color,
    val utilities: Color,
    val entertainment: Color,
    val other: Color,
)

val LightZincChartColors = ZincChartColors(
    food = Color(0xFFEA580C),          // Orange 600
    groceries = Color(0xFF16A34A),     // Green 600
    transport = Color(0xFF2563EB),     // Blue 600
    utilities = Color(0xFF7C3AED),     // Violet 600
    entertainment = Color(0xFFDB2777), // Pink 600
    other = Color(0xFF0D9488),         // Teal 600
)

val DarkZincChartColors = ZincChartColors(
    food = Color(0xFFFB923C),          // Orange 400
    groceries = Color(0xFF4ADE80),     // Green 400
    transport = Color(0xFF60A5FA),     // Blue 400
    utilities = Color(0xFFA78BFA),     // Violet 400
    entertainment = Color(0xFFF472B6), // Pink 400
    other = Color(0xFF2DD4BF),         // Teal 400
)

/**
 * Curated saturated accent palette strictly reserved for Compose Canvas chart slices
 * and category indicator dots (supports both default and user-created categories).
 */
val LightCategoryAccentPalette: List<Color> = listOf(
    Color(0xFFEA580C), // 0: Orange 600 (Food)
    Color(0xFF16A34A), // 1: Green 600 (Groceries)
    Color(0xFF2563EB), // 2: Blue 600 (Transport)
    Color(0xFF7C3AED), // 3: Violet 600 (Utilities)
    Color(0xFFDB2777), // 4: Pink 600 (Entertainment)
    Color(0xFF0D9488), // 5: Teal 600 (Other)
    Color(0xFFDC2626), // 6: Red 600
    Color(0xFFD97706), // 7: Amber 600
    Color(0xFF0284C7), // 8: Sky 600
    Color(0xFF4F46E5), // 9: Indigo 600
)

val DarkCategoryAccentPalette: List<Color> = listOf(
    Color(0xFFFB923C), // 0: Orange 400 (Food)
    Color(0xFF4ADE80), // 1: Green 400 (Groceries)
    Color(0xFF60A5FA), // 2: Blue 400 (Transport)
    Color(0xFFA78BFA), // 3: Violet 400 (Utilities)
    Color(0xFFF472B6), // 4: Pink 400 (Entertainment)
    Color(0xFF2DD4BF), // 5: Teal 400 (Other)
    Color(0xFFF87171), // 6: Red 400
    Color(0xFFFBBF24), // 7: Amber 400
    Color(0xFF38BDF8), // 8: Sky 400
    Color(0xFF818CF8), // 9: Indigo 400
)

/**
 * Saturated status colours reserved strictly for the Compose Canvas
 * monthly budget progress indicator.
 */
@Immutable
data class ZincBudgetColors(
    val track: Color,
    val onTrack: Color,
    val warning: Color,
    val exceeded: Color,
)

val LightZincBudgetColors = ZincBudgetColors(
    track = ZincPalette.Zinc200,
    onTrack = Color(0xFF16A34A),  // Green 600
    warning = Color(0xFFD97706),  // Amber 600
    exceeded = Color(0xFFDC2626), // Red 600
)

val DarkZincBudgetColors = ZincBudgetColors(
    track = ZincPalette.Zinc800,
    onTrack = Color(0xFF4ADE80),  // Green 400
    warning = Color(0xFFFBBF24),  // Amber 400
    exceeded = Color(0xFFF87171), // Red 400
)
