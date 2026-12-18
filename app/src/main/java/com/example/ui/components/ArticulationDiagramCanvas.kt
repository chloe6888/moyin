package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ArticulationGuideId
import com.example.ui.theme.OchreAmber

@Composable
fun InteractiveArticulationCard(
    guide: ArticulationGuideId,
    showConfused: Boolean,
    onToggleComparison: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Toggle between Target Sound and Confused Comparison Sound
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = !showConfused,
                    onClick = { onToggleComparison(false) },
                    label = {
                        Text(
                            text = "目标音 ${guide.targetSymbol}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("articulation_toggle_target"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = showConfused,
                    onClick = { onToggleComparison(true) },
                    label = {
                        Text(
                            text = "易混音 ${guide.confusedSymbol}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("articulation_toggle_confused"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Vector Diagram
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                if (guide == ArticulationGuideId.FOUR_TONES) {
                    FourTonesContourCanvas(
                        highlightComplexTones = showConfused,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                } else {
                    VocalTractDiagramCanvas(
                        guide = guide,
                        showConfused = showConfused,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Title & Cues for Active State
            val activeHeading = if (showConfused) guide.confusedTitle else guide.targetTitle
            val activeCues = if (showConfused) guide.confusedMouthCues else guide.targetMouthCues
            val badgeColor = if (showConfused) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            }

            Text(
                text = activeHeading,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = badgeColor
            )
            Spacer(modifier = Modifier.height(8.dp))

            activeCues.forEach { cue ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .size(6.dp),
                        shape = RoundedCornerShape(3.dp),
                        color = badgeColor
                    ) {}
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = cue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mnemonic calligraphy banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "纠音口诀",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = guide.mnemonic,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun VocalTractDiagramCanvas(
    guide: ArticulationGuideId,
    showConfused: Boolean,
    modifier: Modifier = Modifier
) {
    // Animate morphing smoothly when switching target vs confused sound
    val morph by animateFloatAsState(
        targetValue = if (showConfused) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "vocal_tract_morph"
    )

    val inkLine = MaterialTheme.colorScheme.secondary
    val focusAccent = if (showConfused) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val airflowColor = MaterialTheme.colorScheme.tertiary
    val tongueFill = focusAccent.copy(alpha = 0.22f)
    val teethFill = MaterialTheme.colorScheme.surfaceContainerLowest

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Nasal Cavity & Hard/Soft Palate Roof (Left = Lips/Front, Right = Throat/Back)
            val nasalOpen = when (guide) {
                ArticulationGuideId.N_VS_L -> (1f - morph) // n = nasal open, l = closed
                ArticulationGuideId.IN_VS_ING -> 1f // both nasal
                else -> 0f
            }

            val palatePath = Path().apply {
                moveTo(w * 0.16f, h * 0.28f) // Upper lip outer
                quadraticTo(w * 0.22f, h * 0.24f, w * 0.28f, h * 0.30f) // Alveolar ridge
                quadraticTo(w * 0.46f, h * 0.14f, w * 0.68f, h * 0.26f) // Hard palate arch
                // Soft palate (velum) lowers when nasal cavity opens
                val velumTipY = h * (0.40f + nasalOpen * 0.11f)
                val velumTipX = w * (0.82f - nasalOpen * 0.05f)
                quadraticTo(w * 0.76f, h * 0.32f, velumTipX, velumTipY)
            }
            drawPath(
                path = palatePath,
                color = inkLine,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Nasal cavity upper wall outline
            val nasalRoof = Path().apply {
                moveTo(w * 0.26f, h * 0.12f)
                quadraticTo(w * 0.56f, h * 0.04f, w * 0.86f, h * 0.18f)
                lineTo(w * 0.88f, h * 0.78f) // Posterior pharyngeal wall
            }
            drawPath(
                path = nasalRoof,
                color = inkLine.copy(alpha = 0.45f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // 2. Upper Teeth
            val upperTeethPath = Path().apply {
                moveTo(w * 0.21f, h * 0.31f)
                lineTo(w * 0.255f, h * 0.31f)
                lineTo(w * 0.245f, h * 0.44f)
                lineTo(w * 0.215f, h * 0.44f)
                close()
            }
            drawPath(path = upperTeethPath, color = teethFill)
            drawPath(
                path = upperTeethPath,
                color = inkLine,
                style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
            )

            // 3. Lower Lip & Chin (lifts toward upper teeth for f!)
            val lipTouch = if (guide == ArticulationGuideId.H_VS_F) morph else 0f
            val lowerLipY = h * (0.64f - lipTouch * 0.17f)
            val lowerLipX = w * (0.17f + lipTouch * 0.055f)

            val jawPath = Path().apply {
                moveTo(lowerLipX, lowerLipY)
                quadraticTo(w * 0.15f, h * 0.78f, w * 0.32f, h * 0.86f)
                lineTo(w * 0.76f, h * 0.86f)
            }
            drawPath(
                path = jawPath,
                color = inkLine,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // 4. Tongue Contour (Dynamically shaped per phonetic contrast!)
            val (tipX, tipY, bodyY, rootX, rootY) = when (guide) {
                ArticulationGuideId.H_VS_F -> {
                    // h (morph=0): tongue root raised close to soft palate; f (morph=1): tongue flat/relaxed
                    val rY = h * (0.37f + morph * 0.22f)
                    val bY = h * (0.56f + morph * 0.08f)
                    FiveFloats(w * 0.33f, h * 0.63f, bY, w * 0.67f, rY)
                }
                ArticulationGuideId.Z_VS_ZH -> {
                    // zh (morph=0): curled tip raised toward hard palate; z (morph=1): flat tip near teeth
                    val tX = w * (0.38f - morph * 0.11f)
                    val tY = h * (0.31f + morph * 0.14f)
                    val bY = h * (0.52f + morph * 0.08f)
                    FiveFloats(tX, tY, bY, w * 0.68f, h * 0.56f)
                }
                ArticulationGuideId.N_VS_L -> {
                    // n (morph=0): firm tip on alveolar ridge, body higher; l (morph=1): agile tip, relaxed sides
                    val tX = w * 0.29f
                    val tY = h * (0.31f + morph * 0.03f)
                    val bY = h * (0.48f + morph * 0.11f)
                    FiveFloats(tX, tY, bY, w * 0.68f, h * 0.58f)
                }
                ArticulationGuideId.IN_VS_ING -> {
                    // ing (morph=0): root raised to velum, tip low; in (morph=1): tip raised to alveolar ridge
                    val tX = w * (0.35f - morph * 0.06f)
                    val tY = h * (0.64f - morph * 0.32f)
                    val bY = h * 0.52f
                    val rY = h * (0.33f + morph * 0.26f)
                    FiveFloats(tX, tY, bY, w * 0.68f, rY)
                }
                ArticulationGuideId.FOUR_TONES -> {
                    FiveFloats(w * 0.33f, h * 0.58f, h * 0.56f, w * 0.68f, h * 0.56f)
                }
            }

            val tonguePath = Path().apply {
                moveTo(w * 0.30f, h * 0.80f)
                quadraticTo(w * 0.26f, h * 0.68f, tipX, tipY)
                quadraticTo(w * 0.50f, bodyY, rootX, rootY)
                quadraticTo(w * 0.78f, h * 0.56f, w * 0.76f, h * 0.82f)
                close()
            }
            drawPath(path = tonguePath, color = tongueFill)
            drawPath(
                path = tonguePath,
                color = focusAccent,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 5. Constriction Focal Ring (shows EXACT contact/friction point!)
            val focusPoint = when (guide) {
                ArticulationGuideId.H_VS_F -> Offset(
                    x = w * (0.68f - morph * 0.45f),
                    y = h * (0.33f + morph * 0.13f)
                )
                ArticulationGuideId.Z_VS_ZH -> Offset(
                    x = tipX,
                    y = tipY
                )
                ArticulationGuideId.N_VS_L -> Offset(
                    x = w * (0.54f - morph * 0.22f),
                    y = h * (0.16f + morph * 0.30f)
                )
                ArticulationGuideId.IN_VS_ING -> Offset(
                    x = w * (0.68f - morph * 0.39f),
                    y = h * (0.31f + morph * 0.02f)
                )
                ArticulationGuideId.FOUR_TONES -> Offset(w * 0.5f, h * 0.5f)
            }

            drawCircle(
                color = focusAccent.copy(alpha = 0.22f),
                radius = 18.dp.toPx(),
                center = focusPoint
            )
            drawCircle(
                color = focusAccent,
                radius = 6.dp.toPx(),
                center = focusPoint
            )

            // 6. Dashed Airflow Path
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            val oralAirflow = Path().apply {
                moveTo(w * 0.81f, h * 0.74f)
                quadraticTo(w * 0.76f, h * 0.38f, w * 0.48f, h * 0.38f)
                quadraticTo(w * 0.30f, h * 0.43f, w * 0.11f, h * 0.49f)
            }
            if (nasalOpen < 0.8f || guide == ArticulationGuideId.IN_VS_ING) {
                drawPath(
                    path = oralAirflow,
                    color = airflowColor.copy(alpha = if (nasalOpen > 0.5f) 0.4f else 0.9f),
                    style = Stroke(width = 2.4.dp.toPx(), pathEffect = dashEffect, cap = StrokeCap.Round)
                )
            }
            if (nasalOpen > 0.2f) {
                val nasalAirflow = Path().apply {
                    moveTo(w * 0.82f, h * 0.58f)
                    quadraticTo(w * 0.78f, h * 0.16f, w * 0.50f, h * 0.13f)
                    lineTo(w * 0.24f, h * 0.18f)
                }
                drawPath(
                    path = nasalAirflow,
                    color = airflowColor.copy(alpha = nasalOpen),
                    style = Stroke(width = 2.6.dp.toPx(), pathEffect = dashEffect, cap = StrokeCap.Round)
                )
            }
        }

        // Minimal clear Chinese anatomy labels positioned cleanly
        Text(
            text = "唇齿",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 2.dp, bottom = 10.dp)
        )
        Text(
            text = "硬腭 · 鼻腔",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 0.dp)
        )
        Text(
            text = "软腭 · 舌根",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 18.dp, end = 2.dp)
        )

        val focusLabel = when (guide) {
            ArticulationGuideId.H_VS_F -> if (showConfused) "发力点：上齿轻触下唇" else "发力点：舌根贴近软腭"
            ArticulationGuideId.Z_VS_ZH -> if (showConfused) "发力点：舌尖平抵齿背" else "发力点：舌尖上卷硬腭"
            ArticulationGuideId.N_VS_L -> if (showConfused) "气流路径：舌头两侧出气" else "气流路径：鼻腔共鸣出气"
            ArticulationGuideId.IN_VS_ING -> if (showConfused) "收音点：舌尖抵上齿龈" else "收音点：舌根后抵软腭"
            ArticulationGuideId.FOUR_TONES -> ""
        }
        if (focusLabel.isNotEmpty()) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd),
                shape = RoundedCornerShape(8.dp),
                color = focusAccent.copy(alpha = 0.14f)
            ) {
                Text(
                    text = focusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = focusAccent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private data class FiveFloats(
    val a: Float,
    val b: Float,
    val c: Float,
    val d: Float,
    val e: Float
)

@Composable
private fun FourTonesContourCanvas(
    highlightComplexTones: Boolean,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val w = size.width
            val h = size.height
            val levels = 5
            fun yForPitch(level: Float): Float {
                // level 5 = top, level 1 = bottom
                return h * (1f - (level - 1f) / 4f) * 0.84f + h * 0.08f
            }

            // Draw 5 horizontal pitch staff lines
            for (lv in 1..levels) {
                val y = yForPitch(lv.toFloat())
                drawLine(
                    color = gridColor.copy(alpha = 0.7f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val segW = w / 4f
            val strokeMain = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val strokeDim = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Tone 1: 55
            val t1Path = Path().apply {
                moveTo(segW * 0.18f, yForPitch(5f))
                lineTo(segW * 0.82f, yForPitch(5f))
            }
            drawPath(
                path = t1Path,
                color = if (highlightComplexTones) secondaryColor.copy(alpha = 0.35f) else secondaryColor,
                style = if (highlightComplexTones) strokeDim else strokeMain
            )

            // Tone 2: 35
            val t2Path = Path().apply {
                moveTo(segW * 1.18f, yForPitch(3f))
                quadraticTo(segW * 1.52f, yForPitch(3.6f), segW * 1.82f, yForPitch(5f))
            }
            drawPath(
                path = t2Path,
                color = if (highlightComplexTones) tertiaryColor.copy(alpha = 0.35f) else tertiaryColor,
                style = if (highlightComplexTones) strokeDim else strokeMain
            )

            // Tone 3: 214
            val t3Path = Path().apply {
                moveTo(segW * 2.16f, yForPitch(2f))
                quadraticTo(segW * 2.45f, yForPitch(1f), segW * 2.84f, yForPitch(4f))
            }
            drawPath(
                path = t3Path,
                color = OchreAmber,
                style = strokeMain
            )

            // Tone 4: 51
            val t4Path = Path().apply {
                moveTo(segW * 3.18f, yForPitch(5f))
                lineTo(segW * 3.82f, yForPitch(1f))
            }
            drawPath(
                path = t4Path,
                color = primaryColor,
                style = strokeMain
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text("一声 55", style = MaterialTheme.typography.labelSmall, color = secondaryColor)
            Text("二声 35", style = MaterialTheme.typography.labelSmall, color = tertiaryColor)
            Text("三声 214", style = MaterialTheme.typography.labelSmall, color = OchreAmber, fontWeight = FontWeight.Bold)
            Text("四声 51", style = MaterialTheme.typography.labelSmall, color = primaryColor, fontWeight = FontWeight.Bold)
        }
    }
}
