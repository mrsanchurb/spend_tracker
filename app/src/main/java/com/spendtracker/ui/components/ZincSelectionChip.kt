package com.spendtracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.spendtracker.ui.theme.ZincGeometry
import com.spendtracker.ui.theme.ZincShapeTokens
import com.spendtracker.ui.theme.ZincTheme
import com.spendtracker.ui.theme.hairlineBorder

/**
 * shadcn-inspired Zinc selection chip:
 * - Unselected: flat surface with 1.dp hairline border.
 * - Selected: inverted high-contrast fill (#18181B/#FAFAFA in light, #FAFAFA/#09090B in dark).
 * - Corner radius: 6.dp, elevation: 0.dp.
 */
@Composable
fun ZincSelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
) {
    val colors = ZincTheme.colors
    val containerColor = if (selected) colors.chipSelectedContainer else colors.chipUnselectedContainer
    val contentColor = if (selected) colors.chipSelectedContent else colors.chipUnselectedContent

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ZincShapeTokens.SelectionChip,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = ZincGeometry.CardTonalElevation,
        shadowElevation = ZincGeometry.CardShadowElevation,
        border = if (selected) null else hairlineBorder(colors.chipUnselectedBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    width = 0.5.dp,
                                    color = contentColor.copy(alpha = 0.35f),
                                    shape = CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        ),
                )
            }
            Text(
                text = label,
                style = ZincTheme.typography.labelMedium,
                color = contentColor,
            )
        }
    }
}
