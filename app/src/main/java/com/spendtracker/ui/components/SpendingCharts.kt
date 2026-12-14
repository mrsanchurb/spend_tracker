package com.spendtracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.spendtracker.data.MoneyFormat
import com.spendtracker.data.accentColor
import com.spendtracker.ui.CategoryBreakdownItem
import com.spendtracker.ui.theme.ZincShapeTokens
import com.spendtracker.ui.theme.ZincTheme
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Native Compose Canvas progress bar for the optional monthly budget cap.
 * Shifts colour from green -> amber (>= 75%) -> red (>= 100%) using integer percentage thresholds.
 */
@Composable
fun BudgetProgressCanvas(
    spentPence: Long,
    budgetPence: Long,
    modifier: Modifier = Modifier,
) {
    val budgetColors = ZincTheme.budgetColors
    val percentInt = if (budgetPence <= 0L) 0L else (spentPence * 100L) / budgetPence
    val fillColor = when {
        percentInt >= 100L -> budgetColors.exceeded
        percentInt >= 75L -> budgetColors.warning
        else -> budgetColors.onTrack
    }
    val visualFraction = if (budgetPence <= 0L) {
        0f
    } else {
        spentPence.coerceIn(0L, budgetPence).toFloat() / budgetPence.toFloat()
    }

    Canvas(modifier = modifier.height(8.dp)) {
        val radius = CornerRadius(x = size.height / 2f, y = size.height / 2f)
        drawRoundRect(
            color = budgetColors.track,
            size = size,
            cornerRadius = radius,
        )
        if (visualFraction > 0f) {
            drawRoundRect(
                color = fillColor,
                size = Size(width = size.width * visualFraction, height = size.height),
                cornerRadius = radius,
            )
        }
    }
}

private data class DonutSliceGeometry(
    val categoryKey: String,
    val startAngleDeg: Float,
    val sweepAngleDeg: Float,
    val color: Color,
)

/**
 * Native Compose Canvas donut chart with clean slice gaps, tap-to-filter slices,
 * and an interactive colour-coded legend showing category totals and percentages.
 */
@Composable
fun CategoryDonutChart(
    breakdown: List<CategoryBreakdownItem>,
    totalSpendPence: Long,
    selectedCategoryKey: String?,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZincTheme.colors
    if (breakdown.isEmpty() || totalSpendPence <= 0L) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No spending recorded this month yet.",
                style = ZincTheme.typography.bodyMedium,
                color = colors.mutedText,
            )
        }
        return
    }

    val sliceColors = breakdown.map { it.category.accentColor() }
    val slices = buildList {
        var cursorDeg = 0f
        breakdown.forEachIndexed { index, item ->
            val sweep = (item.totalPence.toFloat() / totalSpendPence.toFloat()) * 360f
            add(
                DonutSliceGeometry(
                    categoryKey = item.category.key,
                    startAngleDeg = cursorDeg,
                    sweepAngleDeg = sweep,
                    color = sliceColors[index],
                ),
            )
            cursorDeg += sweep
        }
    }

    val selectedBreakdown = selectedCategoryKey?.let { key ->
        breakdown.firstOrNull { it.category.key == key }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(184.dp),
            contentAlignment = Alignment.Center,
        ) {
            val strokeWidthDp = 24.dp
            Canvas(
                modifier = Modifier
                    .size(176.dp)
                    .pointerInput(slices) {
                        detectTapGestures { tapOffset ->
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val dx = tapOffset.x - centerX
                            val dy = tapOffset.y - centerY
                            val dist = hypot(dx, dy)
                            val strokePx = strokeWidthDp.toPx()
                            val outerRadius = minOf(centerX, centerY)
                            val innerRadius = outerRadius - strokePx
                            val touchSlop = 14.dp.toPx()

                            if (dist in (innerRadius - touchSlop)..(outerRadius + touchSlop)) {
                                val angle = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f) + 360f) % 360f
                                val hit = slices.firstOrNull { slice ->
                                    angle >= slice.startAngleDeg && angle < (slice.startAngleDeg + slice.sweepAngleDeg)
                                } ?: slices.lastOrNull()
                                if (hit != null) {
                                    onCategoryClick(hit.categoryKey)
                                }
                            }
                        }
                    },
            ) {
                val strokePx = strokeWidthDp.toPx()
                val arcDiameter = size.minDimension - strokePx
                val topLeft = Offset(
                    x = (size.width - arcDiameter) / 2f,
                    y = (size.height - arcDiameter) / 2f,
                )
                val arcSize = Size(arcDiameter, arcDiameter)
                val gapDegrees = if (slices.size > 1) 3.5f else 0f

                slices.forEach { slice ->
                    val isDimmed = selectedCategoryKey != null && slice.categoryKey != selectedCategoryKey
                    val drawColor = if (isDimmed) slice.color.copy(alpha = 0.25f) else slice.color
                    val adjustedSweep = if (slices.size > 1) {
                        (slice.sweepAngleDeg - gapDegrees).coerceAtLeast(1.5f)
                    } else {
                        360f
                    }
                    val drawStart = -90f + slice.startAngleDeg + (gapDegrees / 2f)
                    val activeExtraStroke = if (selectedCategoryKey == slice.categoryKey) 4.dp.toPx() else 0f

                    drawArc(
                        color = drawColor,
                        startAngle = drawStart,
                        sweepAngle = adjustedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = strokePx + activeExtraStroke,
                            cap = StrokeCap.Butt,
                        ),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (selectedBreakdown != null) {
                    Text(
                        text = selectedBreakdown.category.displayName,
                        style = ZincTheme.typography.labelSmall,
                        color = colors.mutedText,
                    )
                    Text(
                        text = MoneyFormat.formatPence(selectedBreakdown.totalPence),
                        style = ZincTheme.tabularTextStyles.transactionAmount,
                        color = colors.primaryText,
                    )
                    Text(
                        text = "${selectedBreakdown.percentageInt}%",
                        style = ZincTheme.tabularTextStyles.legendAmount,
                        color = colors.mutedText,
                    )
                } else {
                    Text(
                        text = "${breakdown.size}",
                        style = ZincTheme.tabularTextStyles.currencyHeadline,
                        color = colors.primaryText,
                    )
                    Text(
                        text = if (breakdown.size == 1) "category" else "categories",
                        style = ZincTheme.typography.labelSmall,
                        color = colors.mutedText,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            breakdown.forEach { item ->
                val isSelected = selectedCategoryKey == item.category.key
                val accent = item.category.accentColor()
                val rowBg = if (isSelected) colors.chipSelectedContainer else Color.Transparent
                val primaryColor = if (isSelected) colors.chipSelectedContent else colors.primaryText
                val secondaryColor = if (isSelected) {
                    colors.chipSelectedContent.copy(alpha = 0.78f)
                } else {
                    colors.mutedText
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ZincShapeTokens.SelectionChip)
                        .background(rowBg)
                        .clickable { onCategoryClick(item.category.key) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(accent),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.category.displayName,
                        style = ZincTheme.typography.bodyMedium,
                        color = primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = MoneyFormat.formatPence(item.totalPence),
                        style = ZincTheme.tabularTextStyles.legendAmount,
                        color = primaryColor,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${item.percentageInt}%",
                        style = ZincTheme.tabularTextStyles.legendAmount,
                        color = secondaryColor,
                        modifier = Modifier.width(36.dp),
                    )
                }
            }
        }
    }
}
