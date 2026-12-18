package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.InkRewardCatalog
import com.example.data.curriculum.InkRewardItem
import com.example.data.local.UserProfileEntity
import com.example.ui.theme.InkSerifFontFamily
import com.example.ui.theme.OchreAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardShopScreen(
    userProfile: UserProfileEntity,
    unlockedRewardIds: Set<String>,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRedeem: (String) -> Unit,
    onEquip: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val equippedTitle = remember(userProfile.equippedTitleId) {
        InkRewardCatalog.resolveTitle(userProfile.equippedTitleId)
    }
    val equippedSeal = remember(userProfile.equippedSealId) {
        InkRewardCatalog.resolveSeal(userProfile.equippedSealId)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "墨韵兑礼",
                            fontFamily = InkSerifFontFamily,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "用每日练声积攒的墨玉，兑换专属雅号与方印",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reward_shop_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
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
            // 1. Balance & Live Equipped Preview Card
            item(key = "balance_preview") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, OchreAmber.copy(alpha = 0.4f))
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
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WorkspacePremium,
                                        contentDescription = null,
                                        tint = OchreAmber,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "当前墨玉余额",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${userProfile.inkJadePoints} 墨玉",
                                    fontFamily = InkSerifFontFamily,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OchreAmber
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                                ) {
                                    Text(
                                        text = "当前雅号：${equippedTitle.name}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            SealPreviewEmblem(
                                sealChars = equippedSeal.sealChars,
                                active = true
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Text(
                                text = "获取方式：每次跟读 +${InkRewardCatalog.POINTS_PER_PRACTICE} · ≥90分额外 +${InkRewardCatalog.POINTS_HIGH_SCORE_BONUS} · 每日三关通关 +${InkRewardCatalog.POINTS_DAILY_CHALLENGE_CLEAR} · 攻克错题 +${InkRewardCatalog.POINTS_MISTAKE_MASTERED}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // 2. Exclusive Ink Titles Section
            item(key = "titles_header") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "专属国风雅号",
                        fontFamily = InkSerifFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "佩戴后展示在首页顶栏、练声档案与打卡分享海报",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(InkRewardCatalog.titles, key = { it.id }) { titleItem ->
                val isOwned = titleItem.isDefault || titleItem.id in unlockedRewardIds
                val isEquipped = userProfile.equippedTitleId == titleItem.id
                TitleRewardRow(
                    item = titleItem,
                    isOwned = isOwned,
                    isEquipped = isEquipped,
                    canAfford = userProfile.inkJadePoints >= titleItem.cost,
                    onRedeem = { onRedeem(titleItem.id) },
                    onEquip = { onEquip(titleItem.id) }
                )
            }

            // 3. Exclusive Seal Stamps Section
            item(key = "seals_header") {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "专属印章篆文",
                        fontFamily = InkSerifFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "佩戴后作为练声档案与高清打卡海报的专属朱砂落款",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val sealRows = InkRewardCatalog.seals.chunked(2)
            items(sealRows.size, key = { idx -> "seal_row_$idx" }) { rowIdx ->
                val rowItems = sealRows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { sealItem ->
                        val isOwned = sealItem.isDefault || sealItem.id in unlockedRewardIds
                        val isEquipped = userProfile.equippedSealId == sealItem.id
                        SealRewardTile(
                            item = sealItem,
                            isOwned = isOwned,
                            isEquipped = isEquipped,
                            canAfford = userProfile.inkJadePoints >= sealItem.cost,
                            onRedeem = { onRedeem(sealItem.id) },
                            onEquip = { onEquip(sealItem.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TitleRewardRow(
    item: InkRewardItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onRedeem: () -> Unit,
    onEquip: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reward_item_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (isEquipped) 1.5.dp else 1.dp,
            color = if (isEquipped) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.name,
                    fontFamily = InkSerifFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            when {
                isEquipped -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "佩戴中",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
                isOwned -> {
                    FilledTonalButton(
                        onClick = onEquip,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("佩戴", style = MaterialTheme.typography.labelMedium)
                    }
                }
                canAfford -> {
                    Button(
                        onClick = onRedeem,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("${item.cost} 墨玉", style = MaterialTheme.typography.labelMedium)
                    }
                }
                else -> {
                    OutlinedButton(
                        onClick = onRedeem,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("${item.cost} 墨玉", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SealRewardTile(
    item: InkRewardItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onRedeem: () -> Unit,
    onEquip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("reward_item_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (isEquipped) 1.5.dp else 1.dp,
            color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SealPreviewEmblem(
                sealChars = item.sealChars,
                active = isOwned
            )

            Text(
                text = item.name,
                fontFamily = InkSerifFontFamily,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = item.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            when {
                isEquipped -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "佩戴中",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                isOwned -> {
                    FilledTonalButton(
                        onClick = onEquip,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text("佩戴方印", style = MaterialTheme.typography.labelMedium)
                    }
                }
                canAfford -> {
                    Button(
                        onClick = onRedeem,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text("兑换 · ${item.cost} 墨玉", style = MaterialTheme.typography.labelMedium)
                    }
                }
                else -> {
                    OutlinedButton(
                        onClick = onRedeem,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text("${item.cost} 墨玉", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun SealPreviewEmblem(
    sealChars: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val sealColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Box(
        modifier = modifier
            .size(60.dp)
            .border(2.dp, sealColor, RoundedCornerShape(10.dp))
            .padding(3.dp)
            .border(0.75.dp, sealColor.copy(alpha = 0.6f), RoundedCornerShape(7.dp))
            .background(sealColor.copy(alpha = if (active) 0.10f else 0.04f), RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = sealChars.take(2),
                fontFamily = InkSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 17.sp,
                color = sealColor
            )
            Text(
                text = sealChars.drop(2).take(2),
                fontFamily = InkSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 17.sp,
                color = sealColor
            )
        }
    }
}
