package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import com.example.ui.CustomInputUiState
import com.example.ui.components.SampleModeNoticeBanner
import com.example.ui.theme.InkSerifFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    category: PhoneticCategory,
    selectedSubGroup: String?,
    customPhrases: List<PracticeItem>,
    customInputState: CustomInputUiState,
    bestScoreByItemId: Map<String, Int>,
    onBack: () -> Unit,
    onSelectSubGroup: (String?) -> Unit,
    onOpenPractice: (PracticeItem) -> Unit,
    onCustomInputChange: (String) -> Unit,
    onSubmitCustomPhrase: () -> Unit,
    onDeleteCustomPhrase: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val allCategoryItems = remember(category, customPhrases) {
        if (category == PhoneticCategory.CUSTOM) {
            customPhrases
        } else {
            CuratedCurriculum.itemsForCategory(category)
        }
    }

    val subGroups = remember(category) {
        if (category == PhoneticCategory.CUSTOM) {
            emptyList()
        } else {
            CuratedCurriculum.subGroupsForCategory(category)
        }
    }

    val visibleItems = remember(allCategoryItems, selectedSubGroup) {
        if (selectedSubGroup.isNullOrBlank()) {
            allCategoryItems
        } else {
            allCategoryItems.filter { it.subGroup == selectedSubGroup }
        }
    }

    val masteredCount = remember(allCategoryItems, bestScoreByItemId) {
        allCategoryItems.count { (bestScoreByItemId[it.id] ?: 0) >= 85 }
    }

    val nextRecommended = remember(allCategoryItems, bestScoreByItemId) {
        allCategoryItems.firstOrNull { (bestScoreByItemId[it.id] ?: 0) < 85 }
            ?: allCategoryItems.firstOrNull()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = category.displayName,
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (category == PhoneticCategory.CUSTOM) {
                                "已保存 ${allCategoryItems.size} 条自定义词句"
                            } else {
                                "已达标 $masteredCount / ${allCategoryItems.size} 节（≥85分）"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("category_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    if (category != PhoneticCategory.CUSTOM && nextRecommended != null) {
                        TextButton(
                            onClick = { onOpenPractice(nextRecommended) },
                            modifier = Modifier.testTag("category_continue_next_button")
                        ) {
                            Text("继续练声", fontWeight = FontWeight.SemiBold)
                        }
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact single-line progress bar for curated categories
            if (category != PhoneticCategory.CUSTOM) {
                item(key = "progress_bar") {
                    val progress = if (allCategoryItems.isNotEmpty()) {
                        masteredCount.toFloat() / allCategoryItems.size
                    } else 0f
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
                                val count = allCategoryItems.count { it.subGroup == group }
                                FilterChip(
                                    selected = selectedSubGroup == group,
                                    onClick = { onSelectSubGroup(group) },
                                    label = {
                                        Text(
                                            text = "$group ($count)",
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

            if (category == PhoneticCategory.CUSTOM) {
                item(key = "custom_composer") {
                    CustomPhraseComposerCard(
                        state = customInputState,
                        onInputChange = onCustomInputChange,
                        onSubmit = onSubmitCustomPhrase
                    )
                }
            }

            if (visibleItems.isEmpty() && category == PhoneticCategory.CUSTOM) {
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
                                text = "在上方输入平时易错的词语或短句，即可注音并加入专属练声本。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(visibleItems, key = { it.id }) { item ->
                    StreamlinedPracticeItemCard(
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
}

@Composable
private fun StreamlinedPracticeItemCard(
    item: PracticeItem,
    bestScore: Int?,
    onClick: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    val isMastered = (bestScore ?: 0) >= 85

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("practice_item_${item.id}"),
        shape = RoundedCornerShape(16.dp),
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.text,
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.pinyin}  ·  ${item.contrastPair}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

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
            } else if (bestScore != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isMastered) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isMastered) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "已达标",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "${bestScore}分",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isMastered) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "开始练习",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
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
                style = MaterialTheme.typography.titleMedium,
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
