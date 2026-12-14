package com.spendtracker.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.spendtracker.ui.theme.ZincGeometry
import com.spendtracker.ui.theme.ZincShapeTokens
import com.spendtracker.ui.theme.ZincTheme
import com.spendtracker.ui.theme.hairlineBorder

/**
 * A flat, crisp card container following the shadcn-inspired Zinc visual system:
 * - `0.dp` shadow and tonal elevation.
 * - `1.dp` hairline border (`BorderStroke(1.dp, borderColor)`).
 * - Crisp `8.dp` rounded corners by default.
 */
@Composable
fun BorderedCard(
    modifier: Modifier = Modifier,
    shape: Shape = ZincShapeTokens.Card,
    containerColor: Color = ZincTheme.colors.surface,
    contentColor: Color = ZincTheme.colors.primaryText,
    borderColor: Color = ZincTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = ZincGeometry.CardTonalElevation,
        shadowElevation = ZincGeometry.CardShadowElevation,
        border = hairlineBorder(borderColor),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Interactive overload of [BorderedCard] that preserves flat `0.dp` elevation
 * and `1.dp` hairline border styling.
 */
@Composable
fun BorderedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ZincShapeTokens.Card,
    containerColor: Color = ZincTheme.colors.surface,
    contentColor: Color = ZincTheme.colors.primaryText,
    borderColor: Color = ZincTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = ZincGeometry.CardTonalElevation,
        shadowElevation = ZincGeometry.CardShadowElevation,
        border = hairlineBorder(borderColor),
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Preview(name = "BorderedCard - Light", showBackground = true, backgroundColor = 0xFFFAFAFA)
@Composable
private fun BorderedCardLightPreview() {
    ZincTheme(darkTheme = false) {
        BorderedCardPreviewContent()
    }
}

@Preview(name = "BorderedCard - Dark", showBackground = true, backgroundColor = 0xFF09090B)
@Composable
private fun BorderedCardDarkPreview() {
    ZincTheme(darkTheme = true) {
        BorderedCardPreviewContent()
    }
}

@Composable
private fun BorderedCardPreviewContent() {
    Surface(
        color = ZincTheme.colors.background,
        contentColor = ZincTheme.colors.primaryText,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BorderedCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Monthly Spend",
                    style = ZincTheme.typography.labelMedium,
                    color = ZincTheme.colors.mutedText,
                )
                Text(
                    text = "£428.50",
                    style = ZincTheme.tabularTextStyles.monthlyTotal,
                    color = ZincTheme.colors.primaryText,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
