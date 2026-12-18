package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.model.ArticulationGuideId
import com.example.data.model.PracticeItem
import com.example.ui.components.InteractiveArticulationCard
import com.example.ui.theme.InkSerifFontFamily

@Composable
fun ArticulationGuideScreen(
    selectedGuide: ArticulationGuideId,
    showConfused: Boolean,
    onSelectGuide: (ArticulationGuideId) -> Unit,
    onToggleComparison: (Boolean) -> Unit,
    onSpeakExample: (String) -> Unit,
    onStartMatchingPractice: (PracticeItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "口型舌位图鉴",
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "点击切换目标音与易混音，直观观察唇齿、舌位与气流走向差异",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "guide_tabs") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ArticulationGuideId.entries, key = { it.name }) { guide ->
                    val selected = guide == selectedGuide
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectGuide(guide) },
                        label = {
                            Text(
                                text = when (guide) {
                                    ArticulationGuideId.H_VS_F -> "h / f 对比"
                                    ArticulationGuideId.Z_VS_ZH -> "z / zh 平翘舌"
                                    ArticulationGuideId.N_VS_L -> "n / l 鼻边音"
                                    ArticulationGuideId.IN_VS_ING -> "前后鼻音"
                                    ArticulationGuideId.FOUR_TONES -> "四声调值"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        modifier = Modifier.testTag("guide_chip_${guide.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    )
                }
            }
        }

        item(key = "interactive_card") {
            InteractiveArticulationCard(
                guide = selectedGuide,
                showConfused = showConfused,
                onToggleComparison = onToggleComparison
            )
        }

        item(key = "contrast_pairs") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "最小对立词对比听辨",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "点击任意词卡即可听标准普通话慢速对比朗读",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    selectedGuide.quickDrillPairs.forEach { (leftWord, rightWord) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PairListenTile(
                                text = leftWord,
                                isTarget = true,
                                onClick = { onSpeakExample(leftWord.takeWhile { it != ' ' }) },
                                modifier = Modifier.weight(1f)
                            )
                            PairListenTile(
                                text = rightWord,
                                isTarget = false,
                                onClick = { onSpeakExample(rightWord.takeWhile { it != ' ' }) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val matchingItem = CuratedCurriculum.allItems.firstOrNull {
                        it.articulationGuideId == selectedGuide
                    } ?: CuratedCurriculum.allItems.first()

                    Button(
                        onClick = { onStartMatchingPractice(matchingItem) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guide_start_drill_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("进入「${matchingItem.focusPhoneme}」实战跟读")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PairListenTile(
    text: String,
    isTarget: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isTarget) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
    }
    val tint = if (isTarget) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "听读 $text",
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
