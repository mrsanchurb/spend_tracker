package com.spendtracker.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Flat & crisp geometry tokens following the shadcn-inspired Zinc specification:
 * - Zero shadow and tonal elevation on cards.
 * - 1.dp hairline borders.
 * - 6.dp to 8.dp corner radii across cards, inputs, buttons, and selection chips.
 */
object ZincGeometry {
    val CardShadowElevation: Dp = 0.dp
    val CardTonalElevation: Dp = 0.dp
    val BorderWidth: Dp = 1.dp
    val CornerRadiusSmall: Dp = 6.dp
    val CornerRadiusMedium: Dp = 8.dp
}

/**
 * Semantic component shapes within the 6.dp–8.dp corner radius range.
 */
object ZincShapeTokens {
    val Card: Shape = RoundedCornerShape(ZincGeometry.CornerRadiusMedium)
    val Input: Shape = RoundedCornerShape(ZincGeometry.CornerRadiusSmall)
    val Button: Shape = RoundedCornerShape(ZincGeometry.CornerRadiusSmall)
    val SelectionChip: Shape = RoundedCornerShape(ZincGeometry.CornerRadiusSmall)
    val BottomSheet: Shape = RoundedCornerShape(
        topStart = ZincGeometry.CornerRadiusMedium,
        topEnd = ZincGeometry.CornerRadiusMedium,
    )
}

/**
 * Material 3 [Shapes] scale constrained to crisp 6.dp–8.dp corners.
 */
val ZincShapes = Shapes(
    extraSmall = RoundedCornerShape(ZincGeometry.CornerRadiusSmall),
    small = RoundedCornerShape(ZincGeometry.CornerRadiusSmall),
    medium = RoundedCornerShape(ZincGeometry.CornerRadiusMedium),
    large = RoundedCornerShape(ZincGeometry.CornerRadiusMedium),
    extraLarge = RoundedCornerShape(ZincGeometry.CornerRadiusMedium),
)

/**
 * Creates a standard 1.dp hairline [BorderStroke] using [color].
 */
fun hairlineBorder(color: Color): BorderStroke = BorderStroke(
    width = ZincGeometry.BorderWidth,
    color = color,
)
