package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.ChallengeStage
import com.example.data.curriculum.DailyChallengeSnapshot
import com.example.data.curriculum.InkBadge
import com.example.data.curriculum.InkBadgeAccent
import com.example.share.InkPosterGenerator
import com.example.share.PosterThemeStyle
import com.example.ui.theme.InkSerifFontFamily
import com.example.ui.theme.OchreAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengeScreen(
    snapshot: DailyChallengeSnapshot,
    badges: List<InkBadge>,
    radarScores: List<Pair<String, Int>>,
    equippedTitle: String = "初砚学童",
    equippedSealChars: String = "勤学正音",
    onBack: () -> Unit,
    onStartStage: (ChallengeStage) -> Unit,
    onShareFeedback: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showPosterSheet by remember { mutableStateOf(false) }
    var posterStyle by remember { mutableStateOf(PosterThemeStyle.XUAN_PAPER) }
    var selectedBadgeId by remember(badges) {
        mutableStateOf(
            badges.lastOrNull { it.unlocked }?.id ?: badges.firstOrNull()?.id
        )
    }

    val featuredBadge = remember(badges, selectedBadgeId) {
        badges.firstOrNull { it.id == selectedBadgeId } ?: badges.firstOrNull()
    }
    val unlockedCount = badges.count { it.unlocked }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "每日闯关打卡",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = snapshot.displayDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("challenge_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { showPosterSheet = true },
                        modifier = Modifier.testTag("challenge_open_poster_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("分享海报")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Streak & Progress Summary Card
            item(key = "streak_header") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = if (snapshot.isAllCleared) {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (snapshot.isAllCleared) Icons.Filled.EmojiEvents else Icons.Outlined.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (snapshot.isAllCleared) "今日三关圆满通关！" else "每日三关正音闯关",
                                        fontFamily = InkSerifFontFamily,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "已连续闯关 ${snapshot.challengeStreakDays} 天 · 累计通关 ${snapshot.totalChallengesCompleted} 次",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "今日进度：${snapshot.clearedCount} / 3 关",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (snapshot.todayAverageScore > 0) "今日均分 ${snapshot.todayAverageScore} 分" else "通关 3 关即完成今日打卡",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { snapshot.clearedCount / 3f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (snapshot.isAllCleared) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )

                        Button(
                            onClick = {
                                if (snapshot.isAllCleared) {
                                    showPosterSheet = true
                                } else {
                                    val nextStage = snapshot.stages.firstOrNull { !it.isCleared }
                                        ?: snapshot.stages.first()
                                    onStartStage(nextStage)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("challenge_primary_cta"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (snapshot.isAllCleared) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        ) {
                            Icon(
                                imageVector = if (snapshot.isAllCleared) Icons.Outlined.AutoAwesome else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (snapshot.isAllCleared) {
                                    "生成并分享今日墨韵打卡海报"
                                } else {
                                    "开启第 ${snapshot.clearedCount + 1} 关挑战"
                                }
                            )
                        }
                    }
                }
            }

            // 2. Three Gauntlet Stage Cards
            item(key = "stages_title") {
                Text(
                    text = "今日三关关卡",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(snapshot.stages.size, key = { idx -> "stage_${snapshot.stages[idx].stageNumber}" }) { idx ->
                val stage = snapshot.stages[idx]
                ChallengeStageCard(
                    stage = stage,
                    onClick = { onStartStage(stage) }
                )
            }

            // 3. Ink-Charm Badge Collection Gallery
            item(key = "badges_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "墨韵徽章馆",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "连续闯关解锁新印记，点击已解锁徽章可设为海报主印",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$unlockedCount / ${badges.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 2-column grid of Ink Badges
            val badgeRows = badges.chunked(2)
            items(badgeRows.size, key = { r -> "badge_row_$r" }) { rowIdx ->
                val rowBadges = badgeRows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowBadges.forEach { badge ->
                        InkBadgeTile(
                            badge = badge,
                            isFeatured = badge.id == selectedBadgeId,
                            onClick = {
                                if (badge.unlocked) {
                                    selectedBadgeId = badge.id
                                    onShareFeedback("已将「${badge.title}」设为分享海报主徽章")
                                } else {
                                    onShareFeedback("解锁条件：${badge.unlockRequirement}")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowBadges.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Bottom Share Poster Button
            item(key = "poster_bottom_cta") {
                FilledTonalButton(
                    onClick = { showPosterSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("challenge_preview_poster_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("预览并生成精美墨韵分享海报")
                }
            }

            item(key = "bottom_space") {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    // Poster Preview & Share Modal Bottom Sheet
    if (showPosterSheet) {
        val coroutineScope = rememberCoroutineScope()
        var isSharing by remember { mutableStateOf(false) }
        val posterBitmap by produceState<Bitmap?>(
            initialValue = null,
            snapshot,
            featuredBadge,
            radarScores,
            posterStyle,
            equippedTitle,
            equippedSealChars
        ) {
            value = null
            value = withContext(Dispatchers.Default) {
                InkPosterGenerator.renderPosterBitmap(
                    context = context,
                    snapshot = snapshot,
                    featuredBadge = featuredBadge,
                    radarScores = radarScores,
                    style = posterStyle,
                    equippedTitle = equippedTitle,
                    equippedSealChars = equippedSealChars
                )
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showPosterSheet = false },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "墨韵打卡分享海报",
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PosterThemeStyle.entries.forEach { style ->
                        FilterChip(
                            selected = posterStyle == style,
                            onClick = { posterStyle = style },
                            label = { Text(style.displayName) },
                            modifier = Modifier.testTag("poster_style_${style.name.lowercase()}")
                        )
                    }
                }

                // Live High-Res Rendered Poster Preview
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(2f / 3f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    val rendered = posterBitmap
                    if (rendered != null) {
                        Image(
                            bitmap = rendered.asImageBitmap(),
                            contentDescription = "墨韵打卡海报预览",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                }

                Button(
                    onClick = {
                        val rendered = posterBitmap ?: return@Button
                        if (isSharing) return@Button
                        isSharing = true
                        coroutineScope.launch {
                            val saveResult = withContext(Dispatchers.IO) {
                                InkPosterGenerator.savePosterToCache(context, rendered)
                            }
                            val shareResult = saveResult.mapCatching { file ->
                                InkPosterGenerator.launchShareChooser(context, file).getOrThrow()
                            }
                            isSharing = false
                            if (shareResult.isSuccess) {
                                onShareFeedback("海报已生成，正在调起系统分享")
                                showPosterSheet = false
                            } else {
                                onShareFeedback("分享调起失败：${shareResult.exceptionOrNull()?.localizedMessage ?: "请重试"}")
                            }
                        }
                    },
                    enabled = posterBitmap != null && !isSharing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("poster_share_now_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    if (isSharing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("正在生成海报…")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("一键分享至好友或朋友圈")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeStageCard(
    stage: ChallengeStage,
    onClick: () -> Unit
) {
    val accent = if (stage.isCleared) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("challenge_stage_${stage.stageNumber}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (stage.isCleared) accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (stage.isCleared) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "已通关",
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = "${stage.stageNumber}",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stage.stageTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(
                        text = stage.item.focusPhoneme,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = stage.item.text,
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stage.item.pinyin,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (stage.isCleared) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            ) {
                Text(
                    text = if (stage.isCleared) "${stage.score} 分" else "去闯关",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (stage.isCleared) {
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

@Composable
private fun InkBadgeTile(
    badge: InkBadge,
    isFeatured: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (badge.accent) {
        InkBadgeAccent.VERMILION -> MaterialTheme.colorScheme.primary
        InkBadgeAccent.INDIGO -> MaterialTheme.colorScheme.secondary
        InkBadgeAccent.JADE -> MaterialTheme.colorScheme.tertiary
        InkBadgeAccent.OCHRE -> OchreAmber
        InkBadgeAccent.CRIMSON_GOLD -> Color(0xFF8C2D38)
    }
    val effectiveColor = if (badge.unlocked) accentColor else MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("ink_badge_${badge.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (badge.unlocked) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isFeatured && badge.unlocked) 1.8.dp else 1.dp,
            color = if (isFeatured && badge.unlocked) accentColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Traditional Seal Emblem
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .border(2.dp, effectiveColor, RoundedCornerShape(10.dp))
                    .padding(3.dp)
                    .border(0.75.dp, effectiveColor.copy(alpha = 0.6f), RoundedCornerShape(7.dp))
                    .background(effectiveColor.copy(alpha = if (badge.unlocked) 0.10f else 0.04f), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (badge.unlocked) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = badge.sealChars.take(2),
                            fontFamily = InkSerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 17.sp,
                            color = effectiveColor
                        )
                        Text(
                            text = badge.sealChars.drop(2).take(2),
                            fontFamily = InkSerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 17.sp,
                            color = effectiveColor
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "未解锁",
                        tint = effectiveColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Text(
                text = badge.title,
                fontFamily = InkSerifFontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (badge.unlocked) {
                    if (isFeatured) "已选为海报主印" else "已解锁 · 点击选用"
                } else {
                    badge.unlockRequirement
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (badge.unlocked) effectiveColor else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (!badge.unlocked) {
                LinearProgressIndicator(
                    progress = {
                        (badge.currentProgress.toFloat() / badge.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = accentColor.copy(alpha = 0.65f),
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }
        }
    }
}
