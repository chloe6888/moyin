package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.InkRewardCatalog
import com.example.data.local.CategoryStatsRow
import com.example.data.local.PracticeRecordEntity
import com.example.data.local.PracticeStatsAggregate
import com.example.data.local.UserProfileEntity
import com.example.data.model.PhoneticCategory
import com.example.ui.components.PronunciationRadarCard
import com.example.ui.components.RadarDimension
import com.example.ui.components.SampleModeNoticeBanner
import com.example.ui.theme.InkSerifFontFamily
import com.example.ui.theme.OchreAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    userProfile: UserProfileEntity,
    todayCount: Int,
    overallStats: PracticeStatsAggregate,
    categoryStats: Map<String, CategoryStatsRow>,
    recentRecords: List<PracticeRecordEntity>,
    mistakeCount: Int,
    unlockedBadgeCount: Int,
    totalBadgeCount: Int,
    onOpenDailyChallenge: () -> Unit,
    onOpenRewardShop: () -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onPracticeCategory: (PhoneticCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedTitle = remember(userProfile.equippedTitleId) {
        InkRewardCatalog.resolveTitle(userProfile.equippedTitleId)
    }
    val equippedSeal = remember(userProfile.equippedSealId) {
        InkRewardCatalog.resolveSeal(userProfile.equippedSealId)
    }
    val hasRecords = overallStats.totalCount > 0
    val avgScore = remember(overallStats) {
        if (overallStats.totalCount == 0) 0 else (overallStats.avgOverall ?: 0.0).toInt()
    }

    val radarDimensions = remember(overallStats, categoryStats) {
        val avgInitial = if (hasRecords) (overallStats.avgInitial ?: 0.0).toInt() else 0
        val avgFinal = if (hasRecords) (overallStats.avgFinal ?: 0.0).toInt() else 0
        val avgTone = if (hasRecords) (overallStats.avgTone ?: 0.0).toInt() else 0
        val avgFluency = if (hasRecords) (overallStats.avgFluency ?: 0.0).toInt() else 0

        // Contrast discrimination mastery (h/f & retroflex/nasal pairs across all history)
        val hfRow = categoryStats[PhoneticCategory.HF_INITIALS.name]
        val rnRow = categoryStats[PhoneticCategory.RETROFLEX_NASAL.name]
        val contrastCount = (hfRow?.practiceCount ?: 0) + (rnRow?.practiceCount ?: 0)
        val avgContrast = when {
            contrastCount > 0 -> {
                val weightedSum = (hfRow?.avgOverall ?: 0.0) * (hfRow?.practiceCount ?: 0) +
                    (rnRow?.avgOverall ?: 0.0) * (rnRow?.practiceCount ?: 0)
                (weightedSum / contrastCount).toInt()
            }
            hasRecords -> avgInitial
            else -> 0
        }

        listOf(
            RadarDimension(
                label = "声母",
                score = avgInitial,
                description = "衡量 h/f、平翘舌、n/l 等字头起音的舌位与唇齿发力准确度。建议重点巩固 h 音节不咬唇、舌根后抬的发声习惯。",
                recommendedCategory = PhoneticCategory.HF_INITIALS
            ),
            RadarDimension(
                label = "韵母",
                score = avgFinal,
                description = "反映前后鼻音（in/ing、en/eng）归音完整度与口型饱满度，决定字尾清晰度与普通话共鸣质感。",
                recommendedCategory = PhoneticCategory.RETROFLEX_NASAL
            ),
            RadarDimension(
                label = "声调",
                score = avgTone,
                description = "衡量阴平(55)、阳平(35)、上声(214)、去声(51)五度调值轮廓及轻声变调的自然贴合度。",
                recommendedCategory = PhoneticCategory.TONES_TWISTERS
            ),
            RadarDimension(
                label = "流利度",
                score = avgFluency,
                description = "综合评估语速节奏均匀性、连读衔接与换气稳定性。配合绕口令由 0.7x 慢速向常速递增能快速提升流利度。",
                recommendedCategory = PhoneticCategory.TONES_TWISTERS
            ),
            RadarDimension(
                label = "辨析力",
                score = avgContrast,
                description = "衡量易混音对立词（如湖/福、知道/资助、牛奶/榴莲）连续切换时的肌肉控制与辨音准确率。",
                recommendedCategory = PhoneticCategory.HF_INITIALS
            )
        )
    }

    val categoryAverages = remember(categoryStats) {
        listOf(
            PhoneticCategory.HF_INITIALS,
            PhoneticCategory.RETROFLEX_NASAL,
            PhoneticCategory.TONES_TWISTERS
        ).map { cat ->
            val row = categoryStats[cat.name]
            val avg = (row?.avgOverall ?: 0.0).toInt()
            val count = row?.practiceCount ?: 0
            Triple(cat, avg, count)
        }
    }

    val timeFormatter = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "练声档案",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenRewardShop)
                        ) {
                            Text(
                                text = equippedTitle.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "记录每一次吐字归音的细微进步",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SealPreviewEmblem(
                    sealChars = equippedSeal.sealChars,
                    active = true,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenRewardShop)
                )
            }
        }

        // 1. Core KPI Overview Card
        item(key = "kpi_summary") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBlock(label = "连续打卡", value = "${userProfile.streakDays} 天")
                        StatBlock(label = "累计测评", value = "${overallStats.totalCount} 次")
                        StatBlock(
                            label = "平均分",
                            value = if (avgScore > 0) "$avgScore" else "--"
                        )
                        StatBlock(label = "错题数", value = "$mistakeCount")
                    }

                    val progress = (todayCount.toFloat() / userProfile.dailyGoal.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "今日练声进度",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$todayCount / ${userProfile.dailyGoal} 句",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                }
            }
        }

        // 2. Five-Dimension Pronunciation Ability Radar Chart
        item(key = "ability_radar") {
            PronunciationRadarCard(
                dimensions = radarDimensions,
                hasData = hasRecords,
                onPracticeCategory = onPracticeCategory
            )
        }

        // 2.5 Ink Badges & Check-In Share Poster Entry
        item(key = "ink_badges_entry") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenDailyChallenge)
                    .testTag("profile_open_challenge_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "墨韵徽章墙与打卡海报",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "墨韵徽章墙 · $unlockedBadgeCount / $totalBadgeCount 枚",
                                fontFamily = InkSerifFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "每日三关闯关解锁朱砂印章，一键生成高清打卡海报",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = onOpenDailyChallenge,
                        modifier = Modifier.testTag("profile_open_challenge_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("去查看", style = MaterialTheme.typography.labelLarge)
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

        // 2.6 Ink-Jade Reward Shop Entry
        item(key = "reward_shop_entry") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenRewardShop)
                    .testTag("profile_open_reward_shop_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, OchreAmber.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = OchreAmber.copy(alpha = 0.14f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.WorkspacePremium,
                                    contentDescription = "墨韵兑礼",
                                    tint = OchreAmber,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "墨韵兑礼 · ${userProfile.inkJadePoints} 墨玉",
                                fontFamily = InkSerifFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "兑换专属国风雅号与印章篆文，彰显正音修为",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = onOpenRewardShop,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("去兑换", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 3. Category Mastery Bars
        item(key = "category_mastery") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "各发音专项掌握度",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    categoryAverages.forEach { (cat, avg, count) ->
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cat.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (count > 0) "均分 $avg（已练 $count 次）" else "尚未测评",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (avg / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (cat == PhoneticCategory.HF_INITIALS) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                },
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        }
                    }
                }
            }
        }

        // 4. Daily Goal Settings
        item(key = "daily_goal") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "每日目标句数",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(3, 5, 8, 12).forEach { goal ->
                            FilterChip(
                                selected = userProfile.dailyGoal == goal,
                                onClick = { onUpdateDailyGoal(goal) },
                                label = { Text("$goal 句") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("daily_goal_chip_$goal")
                            )
                        }
                    }
                }
            }
        }

        // 5. Local Storage & Firebase Info Banner
        item(key = "storage_notice") {
            SampleModeNoticeBanner(
                customMessage = "当前练习记录、能力雷达统计与错题本已安全保存在本机数据库中；如需接入实时 Gemini AI 语音诊断及跨设备云端同步，可随时启用 Firebase。"
            )
        }

        // 6. Recent Practice History
        item(key = "history_heading") {
            Text(
                text = "近期练声流水",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (recentRecords.isEmpty()) {
            item(key = "history_empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "完成首次跟读录音后，您的五维能力雷达与诊断记录将展示在这里。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(recentRecords.take(15), key = { it.id }) { rec ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = rec.text,
                                fontFamily = InkSerifFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${rec.focusPhoneme} · 声${rec.initialScore} 韵${rec.finalScore} 调${rec.toneScore} 流${rec.fluencyScore} · ${timeFormatter.format(Date(rec.timestampMillis))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (rec.overallScore >= 85) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ) {
                            Text(
                                text = "${rec.overallScore} 分",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (rec.overallScore >= 85) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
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
private fun StatBlock(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = InkSerifFontFamily,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
