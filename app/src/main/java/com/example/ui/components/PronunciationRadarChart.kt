package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.PhoneticCategory
import com.example.ui.theme.InkSerifFontFamily
import com.example.ui.theme.OchreAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class RadarDimension(
    val label: String,
    val score: Int,
    val description: String,
    val recommendedCategory: PhoneticCategory
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PronunciationRadarCard(
    dimensions: List<RadarDimension>,
    hasData: Boolean,
    onPracticeCategory: (PhoneticCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val safeSelectedIndex = selectedIndex.coerceIn(0, (dimensions.size - 1).coerceAtLeast(0))

    val animatedValues = dimensions.mapIndexed { index, dim ->
        val target = if (hasData) (dim.score.coerceIn(0, 100) / 100f) else 0f
        val anim by animateFloatAsState(
            targetValue = target,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "radar_axis_$index"
        )
        anim
    }

    val weakestDim = remember(dimensions, hasData) {
        if (!hasData || dimensions.isEmpty()) null else dimensions.minByOrNull { it.score }
    }
    val strongestDim = remember(dimensions, hasData) {
        if (!hasData || dimensions.isEmpty()) null else dimensions.maxByOrNull { it.score }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pronunciation_radar_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "个人发音能力雷达",
                        fontFamily = InkSerifFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "声母 · 韵母 · 声调 · 流利度 · 辨析力五维评估",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (hasData && weakestDim != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "优先突破：${weakestDim.label}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Radar Canvas + Peripheral Axis Labels
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp),
                contentAlignment = Alignment.Center
            ) {
                RadarPolygonCanvas(
                    values = animatedValues,
                    selectedIndex = if (hasData) safeSelectedIndex else -1,
                    hasData = hasData,
                    modifier = Modifier
                        .size(204.dp)
                        .testTag("pronunciation_radar_canvas")
                )

                // Crisp positioned labels around the 5 vertices (starting top -90 deg, clockwise)
                if (dimensions.size == 5) {
                    AxisLabelBadge(
                        dim = dimensions[0],
                        hasData = hasData,
                        selected = hasData && safeSelectedIndex == 0,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                    AxisLabelBadge(
                        dim = dimensions[1],
                        hasData = hasData,
                        selected = hasData && safeSelectedIndex == 1,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 66.dp)
                    )
                    AxisLabelBadge(
                        dim = dimensions[2],
                        hasData = hasData,
                        selected = hasData && safeSelectedIndex == 2,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 10.dp, bottom = 4.dp)
                    )
                    AxisLabelBadge(
                        dim = dimensions[3],
                        hasData = hasData,
                        selected = hasData && safeSelectedIndex == 3,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 10.dp, bottom = 4.dp)
                    )
                    AxisLabelBadge(
                        dim = dimensions[4],
                        hasData = hasData,
                        selected = hasData && safeSelectedIndex == 4,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 66.dp)
                    )
                }

                if (!hasData) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "完成首句测评后\n自动点亮五维雷达",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Legend row: dashed 85-point goal vs personal curve
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = MaterialTheme.colorScheme.primary, label = "当前掌握水平")
                Spacer(modifier = Modifier.width(18.dp))
                LegendDot(color = MaterialTheme.colorScheme.tertiary, label = "85分达标基准线")
            }

            // Interactive Dimension Selector Pills (48dp touch targets)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dimensions.forEachIndexed { idx, dim ->
                    val isSelected = idx == safeSelectedIndex
                    val accent = when {
                        !hasData -> MaterialTheme.colorScheme.secondary
                        dim.score >= 85 -> MaterialTheme.colorScheme.tertiary
                        dim.score >= 75 -> OchreAmber
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedIndex = idx }
                            .testTag("radar_dim_chip_$idx"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = dim.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hasData) "${dim.score}" else "--",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }
                }
            }

            // Selected Dimension Micro-Insight Card
            val activeDim = dimensions.getOrNull(safeSelectedIndex)
            if (activeDim != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeDim.label}解析" + if (hasData) " · ${activeDim.score} 分" else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (hasData && strongestDim?.label == activeDim.label) {
                                Text(
                                    text = "优势项",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            } else if (hasData && activeDim.score < 85) {
                                Text(
                                    text = "建议强化",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Text(
                            text = activeDim.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FilledTonalButton(
                            onClick = { onPracticeCategory(activeDim.recommendedCategory) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("radar_recommended_practice_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("针对提升：前往「${activeDim.recommendedCategory.displayName}」")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarPolygonCanvas(
    values: List<Float>,
    selectedIndex: Int,
    hasData: Boolean,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val spokeColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val strokeColor = MaterialTheme.colorScheme.primary
    val benchmarkColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
    val nodeInnerColor = MaterialTheme.colorScheme.surfaceContainerLowest

    Canvas(modifier = modifier) {
        val count = values.size.coerceAtLeast(3)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxRadius = (minOf(size.width, size.height) / 2f) * 0.88f
        val angleStep = (2.0 * PI / count).toFloat()
        val startAngle = (-PI / 2.0).toFloat()

        fun vertexAt(index: Int, ratio: Float): Offset {
            val angle = startAngle + index * angleStep
            val r = maxRadius * ratio
            return Offset(
                x = cx + r * cos(angle),
                y = cy + r * sin(angle)
            )
        }

        // 1. Concentric polygonal grid rings (20%, 40%, 60%, 80%, 100%)
        listOf(0.2f, 0.4f, 0.6f, 0.8f, 1.0f).forEachIndexed { ringIdx, ratio ->
            val ringPath = Path().apply {
                for (i in 0 until count) {
                    val p = vertexAt(i, ratio)
                    if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(
                path = ringPath,
                color = if (ringIdx == 4) spokeColor else gridColor.copy(alpha = 0.75f),
                style = Stroke(width = if (ringIdx == 4) 1.5.dp.toPx() else 1.dp.toPx())
            )
        }

        // 2. Radial axis spokes
        for (i in 0 until count) {
            val outer = vertexAt(i, 1.0f)
            drawLine(
                color = spokeColor.copy(alpha = if (i == selectedIndex) 0.9f else 0.45f),
                start = Offset(cx, cy),
                end = outer,
                strokeWidth = if (i == selectedIndex) 1.8.dp.toPx() else 1.dp.toPx()
            )
        }

        // 3. Dashed 85-point mastery benchmark ring
        val benchmarkPath = Path().apply {
            for (i in 0 until count) {
                val p = vertexAt(i, 0.85f)
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        drawPath(
            path = benchmarkPath,
            color = benchmarkColor,
            style = Stroke(
                width = 1.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )
        )

        // 4. User Mastery Polygon & Nodes
        if (hasData) {
            val dataPath = Path().apply {
                for (i in 0 until count) {
                    val v = values[i].coerceIn(0.08f, 1f)
                    val p = vertexAt(i, v)
                    if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(path = dataPath, color = fillColor)
            drawPath(
                path = dataPath,
                color = strokeColor,
                style = Stroke(
                    width = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            for (i in 0 until count) {
                val v = values[i].coerceIn(0.08f, 1f)
                val p = vertexAt(i, v)
                val isSelected = i == selectedIndex
                if (isSelected) {
                    drawCircle(
                        color = strokeColor.copy(alpha = 0.22f),
                        radius = 11.dp.toPx(),
                        center = p
                    )
                }
                drawCircle(
                    color = strokeColor,
                    radius = if (isSelected) 5.5.dp.toPx() else 4.dp.toPx(),
                    center = p
                )
                drawCircle(
                    color = nodeInnerColor,
                    radius = if (isSelected) 2.2.dp.toPx() else 1.6.dp.toPx(),
                    center = p
                )
            }
        }
    }
}

@Composable
private fun AxisLabelBadge(
    dim: RadarDimension,
    hasData: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dim.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        if (hasData) {
            Text(
                text = "${dim.score}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.size(8.dp),
            shape = RoundedCornerShape(4.dp),
            color = color
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
