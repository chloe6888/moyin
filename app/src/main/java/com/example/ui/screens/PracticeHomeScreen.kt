package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.ChallengeStage
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.curriculum.DailyChallengeSnapshot
import com.example.data.curriculum.InkRewardCatalog
import com.example.data.curriculum.WeekDayCheckIn
import com.example.data.local.UserProfileEntity
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import com.example.ui.theme.InkSerifFontFamily
import com.example.ui.theme.OchreAmber

/**
 * Scheme A Minimalist Home Screen:
 * 1. Minimal Editorial Top Bar (Brand + Equipped Title + Streak/Ink-Jade Pill -> Reward Shop)
 * 2. 7-Day Weekly Ink Check-In Strip (Visual habit reinforcement)
 * 3. Single Primary Focus Card ("今日正音 · 约 2 分钟" with ONE Vermilion CTA)
 * 4. 2x2 Specialized Curriculum Grid (Clean entry to CategoryDetailScreen)
 */
@Composable
fun PracticeHomeScreen(
    customPhrases: List<PracticeItem>,
    userProfile: UserProfileEntity,
    bestScoreByItemId: Map<String, Int>,
    dailyChallengeSnapshot: DailyChallengeSnapshot,
    weeklyCheckInStrip: List<WeekDayCheckIn>,
    unlockedRewardIds: Set<String>,
    onOpenDailyChallenge: () -> Unit,
    onStartChallengeStage: (ChallengeStage) -> Unit,
    onOpenRewardShop: () -> Unit,
    onOpenCategory: (PhoneticCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedTitle = remember(userProfile.equippedTitleId) {
        InkRewardCatalog.resolveTitle(userProfile.equippedTitleId)
    }

    val nextRewardGoal = remember(unlockedRewardIds, userProfile.inkJadePoints) {
        InkRewardCatalog.allRewards
            .filter { !it.isDefault && it.id !in unlockedRewardIds }
            .minByOrNull { it.cost }
    }

    val categoryStats = remember(bestScoreByItemId, customPhrases) {
        PhoneticCategory.entries.associateWith { cat ->
            if (cat == PhoneticCategory.CUSTOM) {
                customPhrases.size to customPhrases.size
            } else {
                val items = CuratedCurriculum.itemsForCategory(cat)
                val mastered = items.count { (bestScoreByItemId[it.id] ?: 0) >= 85 }
                mastered to items.size
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Minimal Editorial Header
        item(key = "minimal_header") {
            MinimalHomeHeader(
                equippedTitleName = equippedTitle.name,
                streakDays = userProfile.streakDays,
                inkJadePoints = userProfile.inkJadePoints,
                onOpenRewardShop = onOpenRewardShop
            )
        }

        // 2. 7-Day Weekly Ink Check-In Strip
        item(key = "weekly_strip") {
            WeeklyInkCheckInStrip(days = weeklyCheckInStrip)
        }

        // 3. Single Focus Card: Today's 2-Minute Daily Gauntlet
        item(key = "today_focus_card") {
            TodayFocusChallengeCard(
                snapshot = dailyChallengeSnapshot,
                currentPoints = userProfile.inkJadePoints,
                nextRewardName = nextRewardGoal?.name,
                nextRewardCost = nextRewardGoal?.cost,
                onPrimaryAction = {
                    if (dailyChallengeSnapshot.isAllCleared) {
                        onOpenDailyChallenge()
                    } else {
                        val nextStage = dailyChallengeSnapshot.stages.firstOrNull { !it.isCleared }
                            ?: dailyChallengeSnapshot.stages.first()
                        onStartChallengeStage(nextStage)
                    }
                },
                onOpenDetails = onOpenDailyChallenge
            )
        }

        // 4. 2x2 Specialized Curriculum Grid
        item(key = "curriculum_grid_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "专项课程",
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "共 ${CuratedCurriculum.allItems.size} 节 · 点击进入",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "curriculum_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val hf = categoryStats.getValue(PhoneticCategory.HF_INITIALS)
                    CategoryGridTile(
                        category = PhoneticCategory.HF_INITIALS,
                        icon = Icons.Filled.GraphicEq,
                        subtitle = "湖/福 · 花/发 辨音",
                        progressText = "${hf.first} / ${hf.second} 已达标",
                        progressRatio = if (hf.second > 0) hf.first.toFloat() / hf.second else 0f,
                        onClick = { onOpenCategory(PhoneticCategory.HF_INITIALS) },
                        modifier = Modifier.weight(1f)
                    )

                    val rn = categoryStats.getValue(PhoneticCategory.RETROFLEX_NASAL)
                    CategoryGridTile(
                        category = PhoneticCategory.RETROFLEX_NASAL,
                        icon = Icons.Filled.RecordVoiceOver,
                        subtitle = "z/zh · n/l · 前后鼻",
                        progressText = "${rn.first} / ${rn.second} 已达标",
                        progressRatio = if (rn.second > 0) rn.first.toFloat() / rn.second else 0f,
                        onClick = { onOpenCategory(PhoneticCategory.RETROFLEX_NASAL) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val tt = categoryStats.getValue(PhoneticCategory.TONES_TWISTERS)
                    CategoryGridTile(
                        category = PhoneticCategory.TONES_TWISTERS,
                        icon = Icons.Outlined.MusicNote,
                        subtitle = "五度调值 · 绕口令",
                        progressText = "${tt.first} / ${tt.second} 已达标",
                        progressRatio = if (tt.second > 0) tt.first.toFloat() / tt.second else 0f,
                        onClick = { onOpenCategory(PhoneticCategory.TONES_TWISTERS) },
                        modifier = Modifier.weight(1f)
                    )

                    val customCount = customPhrases.size
                    CategoryGridTile(
                        category = PhoneticCategory.CUSTOM,
                        icon = Icons.Outlined.EditNote,
                        subtitle = "自由输入自动注音",
                        progressText = if (customCount > 0) "已收 $customCount 条词句" else "添加易错词句",
                        progressRatio = if (customCount > 0) 1f else 0f,
                        isCustom = true,
                        onClick = { onOpenCategory(PhoneticCategory.CUSTOM) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MinimalHomeHeader(
    equippedTitleName: String,
    streakDays: Int,
    inkJadePoints: Int,
    onOpenRewardShop: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "墨韵正音",
                fontFamily = InkSerifFontFamily,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenRewardShop)
            ) {
                Text(
                    text = equippedTitleName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Single compact status & reward-shop pill
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .clickable(onClick = onOpenRewardShop)
                .testTag("home_reward_shop_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalFireDepartment,
                        contentDescription = "连续打卡",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${streakDays}天",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = "墨玉兑礼",
                        tint = OchreAmber,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$inkJadePoints 墨玉",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OchreAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyInkCheckInStrip(days: List<WeekDayCheckIn>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_checkin_strip"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            days.forEach { day ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (day.isToday) "今" else day.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (day.isToday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    val dotBg = when {
                        day.isChallengeCleared -> MaterialTheme.colorScheme.primary
                        day.hasPracticed -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f)
                        day.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    }
                    val dotBorder = when {
                        day.isChallengeCleared -> MaterialTheme.colorScheme.primary
                        day.hasPracticed -> MaterialTheme.colorScheme.tertiary
                        day.isToday -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(dotBg)
                            .border(
                                width = if (day.isToday) 1.5.dp else 1.dp,
                                color = dotBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            day.isChallengeCleared -> {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "已通关",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            day.hasPracticed -> {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.tertiary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayFocusChallengeCard(
    snapshot: DailyChallengeSnapshot,
    currentPoints: Int,
    nextRewardName: String?,
    nextRewardCost: Int?,
    onPrimaryAction: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val nextStage = snapshot.stages.firstOrNull { !it.isCleared } ?: snapshot.stages.firstOrNull()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .testTag("home_daily_challenge_card"),
        shape = RoundedCornerShape(22.dp),
        color = surfaceBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (snapshot.isAllCleared) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            }
        ),
        shadowElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle theme-aware ink wash backdrop
            Image(
                painter = painterResource(id = R.drawable.img_ink_hero_banner_1797497781052),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.14f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                surfaceBg.copy(alpha = 0.72f),
                                surfaceBg.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (snapshot.isAllCleared) "今日三关已圆满通关" else "今日正音 · 约 2 分钟",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (snapshot.isAllCleared) {
                                "今日均分 ${snapshot.todayAverageScore} 分 · 打卡海报已就绪"
                            } else {
                                "三关精练：辨音开声 → 声韵精练 → 绕口终试"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = onOpenDetails,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("home_challenge_details_button")
                    ) {
                        Text(
                            text = "${snapshot.clearedCount}/3 关",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (snapshot.isAllCleared) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }

                // 3-stage compact progress pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val shortTitles = listOf("辨音", "声韵", "绕口")
                    snapshot.stages.forEachIndexed { idx, stage ->
                        val active = !snapshot.isAllCleared && stage.stageNumber == nextStage?.stageNumber
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                stage.isCleared -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                active -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (stage.isCleared) {
                                        "${shortTitles.getOrElse(idx) { "第${idx + 1}关" }} ${stage.score}分"
                                    } else {
                                        "0${idx + 1} ${shortTitles.getOrElse(idx) { "" }}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active || stage.isCleared) FontWeight.SemiBold else FontWeight.Normal,
                                    color = when {
                                        stage.isCleared -> MaterialTheme.colorScheme.onTertiaryContainer
                                        active -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Next stage preview text (if not yet cleared)
                if (!snapshot.isAllCleared && nextStage != null) {
                    Text(
                        text = "下一关：${nextStage.item.text}（${nextStage.item.focusPhoneme}）",
                        fontFamily = InkSerifFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Single Primary CTA on Home Screen
                Button(
                    onClick = onPrimaryAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hero_quick_start_hf_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (snapshot.isAllCleared) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Icon(
                        imageVector = if (snapshot.isAllCleared) Icons.Outlined.AutoAwesome else Icons.Filled.GraphicEq,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (snapshot.isAllCleared) {
                            "查看徽章并生成打卡海报"
                        } else {
                            "开始今日第 ${nextStage?.stageNumber ?: 1} 关"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Motivation footer for Ink-Jade rewards
                val rewardHint = when {
                    !snapshot.isAllCleared -> "通关今日三关可得 +${InkRewardCatalog.POINTS_DAILY_CHALLENGE_CLEAR} 墨玉"
                    nextRewardName != null && nextRewardCost != null -> {
                        val diff = (nextRewardCost - currentPoints).coerceAtLeast(0)
                        if (diff == 0) {
                            "墨玉已足够兑换「$nextRewardName」，点击右上角墨玉前往兑礼"
                        } else {
                            "距兑换「$nextRewardName」还差 $diff 墨玉"
                        }
                    }
                    else -> "已集齐全部国风雅号与印章，继续保持每日清音！"
                }
                Text(
                    text = rewardHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CategoryGridTile(
    category: PhoneticCategory,
    icon: ImageVector,
    subtitle: String,
    progressText: String,
    progressRatio: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCustom: Boolean = false
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("category_tile_${category.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isCustom) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isCustom) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = category.shortLabel,
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCustom) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    }
                )
                if (!isCustom) {
                    LinearProgressIndicator(
                        progress = { progressRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
            }
        }
    }
}
