package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.curriculum.DailyChallengeSnapshot
import com.example.data.local.UserProfileEntity
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import com.example.ui.CustomInputUiState
import com.example.ui.components.SampleModeNoticeBanner
import com.example.ui.theme.InkSerifFontFamily

@Composable
fun PracticeHomeScreen(
    selectedCategory: PhoneticCategory,
    selectedSubGroup: String?,
    customPhrases: List<PracticeItem>,
    customInputState: CustomInputUiState,
    userProfile: UserProfileEntity,
    todayCount: Int,
    bestScoreByItemId: Map<String, Int>,
    dailyChallengeSnapshot: DailyChallengeSnapshot,
    unlockedBadgeCount: Int,
    totalBadgeCount: Int,
    onOpenDailyChallenge: () -> Unit,
    onSelectCategory: (PhoneticCategory) -> Unit,
    onSelectSubGroup: (String?) -> Unit,
    onOpenPractice: (PracticeItem) -> Unit,
    onCustomInputChange: (String) -> Unit,
    onSubmitCustomPhrase: () -> Unit,
    onDeleteCustomPhrase: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allCategoryItems = remember(selectedCategory, customPhrases) {
        if (selectedCategory == PhoneticCategory.CUSTOM) {
            customPhrases
        } else {
            CuratedCurriculum.itemsForCategory(selectedCategory)
        }
    }

    val subGroups = remember(selectedCategory) {
        if (selectedCategory == PhoneticCategory.CUSTOM) {
            emptyList()
        } else {
            CuratedCurriculum.subGroupsForCategory(selectedCategory)
        }
    }

    val visibleItems = remember(allCategoryItems, selectedSubGroup) {
        if (selectedSubGroup.isNullOrBlank()) {
            allCategoryItems
        } else {
            allCategoryItems.filter { it.subGroup == selectedSubGroup }
        }
    }

    val masteredInCategory = remember(allCategoryItems, bestScoreByItemId) {
        allCategoryItems.count { (bestScoreByItemId[it.id] ?: 0) >= 85 }
    }

    val nextRecommendedInCategory = remember(allCategoryItems, bestScoreByItemId) {
        allCategoryItems.firstOrNull { (bestScoreByItemId[it.id] ?: 0) < 85 }
            ?: allCategoryItems.firstOrNull()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Editorial Ink Hero Card
        item(key = "hero_banner") {
            InkHeroCard(
                todayCount = todayCount,
                dailyGoal = userProfile.dailyGoal,
                streakDays = userProfile.streakDays,
                totalUnitCount = CuratedCurriculum.allItems.size,
                onQuickStartHF = {
                    val hfItems = CuratedCurriculum.itemsForCategory(PhoneticCategory.HF_INITIALS)
                    val target = hfItems.firstOrNull { (bestScoreByItemId[it.id] ?: 0) < 85 }
                        ?: hfItems.first()
                    onOpenPractice(target)
                }
            )
        }

        // 1.5 Daily Pinyin / Tongue-Twister Gauntlet Challenge Card
        item(key = "daily_challenge_entry") {
            DailyChallengeHomeCard(
                snapshot = dailyChallengeSnapshot,
                unlockedBadgeCount = unlockedBadgeCount,
                totalBadgeCount = totalBadgeCount,
                onClick = onOpenDailyChallenge
            )
        }

        // 2. Category Selector Tabs with Exact Unit Counts
        item(key = "category_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "专项纠音课程",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "共 ${CuratedCurriculum.allItems.size} 节精品单元",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PhoneticCategory.entries, key = { it.name }) { category ->
                        val selected = category == selectedCategory
                        val count = if (category == PhoneticCategory.CUSTOM) {
                            customPhrases.size
                        } else {
                            CuratedCurriculum.itemsForCategory(category).size
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = "${category.shortLabel} ($count)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.testTag("category_chip_${category.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                        )
                    }
                }
            }
        }

        // 3. Category Progress Banner & Sub-Group Filter Bar (for curated categories)
        if (selectedCategory != PhoneticCategory.CUSTOM) {
            item(key = "category_progress_card") {
                CategoryProgressBanner(
                    category = selectedCategory,
                    masteredCount = masteredInCategory,
                    totalCount = allCategoryItems.size,
                    onContinueNext = {
                        nextRecommendedInCategory?.let(onOpenPractice)
                    }
                )
            }

            if (subGroups.size > 1) {
                item(key = "subgroup_filters") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item(key = "subgroup_all") {
                            FilterChip(
                                selected = selectedSubGroup == null,
                                onClick = { onSelectSubGroup(null) },
                                label = {
                                    Text(
                                        text = "全部 (${allCategoryItems.size})",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("subgroup_chip_all"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                )
                            )
                        }
                        items(subGroups, key = { it }) { group ->
                            val groupCount = allCategoryItems.count { it.subGroup == group }
                            FilterChip(
                                selected = selectedSubGroup == group,
                                onClick = { onSelectSubGroup(group) },
                                label = {
                                    Text(
                                        text = "$group ($groupCount)",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("subgroup_chip_$group"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                )
                            )
                        }
                    }
                }
            }
        }

        // 4. Custom Phrase Entry Composer (when CUSTOM selected)
        if (selectedCategory == PhoneticCategory.CUSTOM) {
            item(key = "custom_composer") {
                CustomPhraseComposerCard(
                    state = customInputState,
                    onInputChange = onCustomInputChange,
                    onSubmit = onSubmitCustomPhrase
                )
            }
        }

        // 5. Drill Items List
        if (visibleItems.isEmpty() && selectedCategory == PhoneticCategory.CUSTOM) {
            item(key = "custom_empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "还没有保存的自定义词句",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "在上方输入您平时容易读错的词语或句子，立即注音并加入专属练声本。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(visibleItems, key = { _, item -> item.id }) { idx, item ->
                PracticeItemCard(
                    unitNumber = idx + 1,
                    item = item,
                    bestScore = bestScoreByItemId[item.id],
                    onClick = { onOpenPractice(item) },
                    onDeleteCustom = if (item.isCustom) {
                        { onDeleteCustomPhrase(item.id) }
                    } else null
                )
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CategoryProgressBanner(
    category: PhoneticCategory,
    masteredCount: Int,
    totalCount: Int,
    onContinueNext: () -> Unit
) {
    val progress = if (totalCount > 0) masteredCount.toFloat() / totalCount else 0f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = category.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                FilledTonalButton(
                    onClick = onContinueNext,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("category_continue_next_button")
                ) {
                    Text("继续练声", style = MaterialTheme.typography.labelLarge)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "达标进度（≥ 85 分）",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$masteredCount / $totalCount 单元",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }
    }
}

@Composable
private fun InkHeroCard(
    todayCount: Int,
    dailyGoal: Int,
    streakDays: Int,
    totalUnitCount: Int,
    onQuickStartHF: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ink_hero_banner_1797497781052),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xF0F8F4EC),
                                Color(0xDCF8F4EC),
                                Color(0x45F8F4EC)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "墨韵正音",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFF1E1B18)
                        )
                        Text(
                            text = "逐字吐纳 · $totalUnitCount 节分阶正音训练",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5E564E)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xE6FCF9F4),
                        border = BorderStroke(1.dp, Color(0xFFDDD3C3))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFB83B2A),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "连续 $streakDays 天 · 今日 $todayCount/$dailyGoal",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF1E1B18)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "攻克 h/f 混淆与易错声韵",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF1E1B18)
                    )
                    Button(
                        onClick = onQuickStartHF,
                        modifier = Modifier.testTag("hero_quick_start_hf_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB83B2A),
                            contentColor = Color(0xFFFFFBF7)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "开始 h 音节专项练习",
                            style = MaterialTheme.typography.labelLarge
                        )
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

@Composable
private fun CustomPhraseComposerCard(
    state: CustomInputUiState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val quickSamples = listOf("湖畔春风拂红花", "黑化肥发灰灰化肥发黑", "凤凰飞过红花湖")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.custom_phrase_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = state.inputText,
                onValueChange = onInputChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_phrase_input"),
                placeholder = {
                    Text(
                        text = stringResource(R.string.custom_phrase_hint),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                isError = state.errorMessage != null,
                supportingText = state.errorMessage?.let { msg ->
                    { Text(text = msg, color = MaterialTheme.colorScheme.error) }
                },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickSamples) { sample ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onInputChange(sample) }
                    ) {
                        Text(
                            text = sample,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onSubmit,
                enabled = !state.isAnnotating,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("annotate_custom_phrase_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isAnnotating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("正在生成拼音与重难点标注…")
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.annotate_and_practice))
                }
            }

            SampleModeNoticeBanner()
        }
    }
}

@Composable
private fun PracticeItemCard(
    unitNumber: Int,
    item: PracticeItem,
    bestScore: Int?,
    onClick: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    val isMastered = (bestScore ?: 0) >= 85

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("practice_item_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (isMastered) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = String.format("%02d", unitNumber),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = item.focusPhoneme,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = item.subGroup,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (bestScore != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isMastered) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "已达标",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                            }
                            Text(
                                text = "${bestScore}分",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isMastered) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                }

                Text(
                    text = item.text,
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = item.pinyin,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "难度",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        repeat(3) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx < item.difficulty) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                            )
                        }
                    }
                    Text(
                        text = item.contrastPair,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onDeleteCustom != null) {
                IconButton(
                    onClick = onDeleteCustom,
                    modifier = Modifier.testTag("delete_custom_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (isMastered) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = if (isMastered) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyChallengeHomeCard(
    snapshot: DailyChallengeSnapshot,
    unlockedBadgeCount: Int,
    totalBadgeCount: Int,
    onClick: () -> Unit
) {
    val progress = (snapshot.clearedCount.toFloat() / snapshot.stages.size.coerceAtLeast(1))
        .coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("home_daily_challenge_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (snapshot.isAllCleared) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            }
        ),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (snapshot.isAllCleared) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "每日闯关与墨韵徽章",
                                tint = if (snapshot.isAllCleared) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "今日三关闯关打卡",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (snapshot.isAllCleared) {
                                "今日三关已全部通关 · 均分 ${snapshot.todayAverageScore} 分"
                            } else {
                                "h/f 辨音 + 平翘舌 + 绕口令 · 已解锁 $unlockedBadgeCount/$totalBadgeCount 枚徽章"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (snapshot.isAllCleared) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (snapshot.isAllCleared) "生成海报" else "去闯关",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (snapshot.isAllCleared) {
                                MaterialTheme.colorScheme.onTertiary
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (snapshot.isAllCleared) {
                                MaterialTheme.colorScheme.onTertiary
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            },
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "今日进度 ${snapshot.clearedCount}/${snapshot.stages.size} 关 · 连续闯关 ${snapshot.challengeStreakDays} 天",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "墨韵徽章 $unlockedBadgeCount/$totalBadgeCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (snapshot.isAllCleared) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }
        }
    }
}

