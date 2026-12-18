package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.curriculum.InkRewardCatalog
import com.example.ui.MainTab
import com.example.ui.MoyunViewModel
import com.example.ui.screens.ArticulationGuideScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.DailyChallengeScreen
import com.example.ui.screens.MistakeBookScreen
import com.example.ui.screens.PracticeHomeScreen
import com.example.ui.screens.PracticeStudioScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardShopScreen
import com.example.ui.theme.MoyunZhengyinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContext = applicationContext
        setContent {
            MoyunZhengyinTheme {
                val vm: MoyunViewModel = viewModel(
                    factory = MoyunViewModel.factory(appContext = appContext)
                )
                MoyunAppRoot(viewModel = vm)
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainDestinations = listOf(
    NavDestination(
        tab = MainTab.PRACTICE,
        labelRes = R.string.nav_practice,
        selectedIcon = Icons.Filled.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq,
        testTag = "nav_tab_practice"
    ),
    NavDestination(
        tab = MainTab.ARTICULATION,
        labelRes = R.string.nav_articulation,
        selectedIcon = Icons.Filled.RecordVoiceOver,
        unselectedIcon = Icons.Outlined.RecordVoiceOver,
        testTag = "nav_tab_articulation"
    ),
    NavDestination(
        tab = MainTab.MISTAKES,
        labelRes = R.string.nav_mistakes,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_tab_mistakes"
    ),
    NavDestination(
        tab = MainTab.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profile"
    )
)

@Composable
private fun MoyunAppRoot(viewModel: MoyunViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val showDailyChallenge by viewModel.showDailyChallenge.collectAsStateWithLifecycle()
    val showRewardShop by viewModel.showRewardShop.collectAsStateWithLifecycle()
    val activeCategoryDetail by viewModel.activeCategoryDetail.collectAsStateWithLifecycle()
    val selectedSubGroup by viewModel.selectedSubGroup.collectAsStateWithLifecycle()
    val selectedGuide by viewModel.selectedGuide.collectAsStateWithLifecycle()
    val showConfused by viewModel.showConfusedComparison.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val customInputState by viewModel.customInputState.collectAsStateWithLifecycle()
    val mistakeFilter by viewModel.mistakeFilterCategory.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDayIfNeeded()
    }

    val recentRecords by viewModel.recentRecords.collectAsStateWithLifecycle()
    val overallStats by viewModel.overallStats.collectAsStateWithLifecycle()
    val categoryStats by viewModel.categoryStats.collectAsStateWithLifecycle()
    val bestScoreByItemId by viewModel.bestScoreByItemId.collectAsStateWithLifecycle()
    val radarSummaryPairs by viewModel.radarSummaryPairs.collectAsStateWithLifecycle()
    val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()
    val customPhrases by viewModel.customPhrases.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val unlockedRewardIds by viewModel.unlockedRewardIds.collectAsStateWithLifecycle()
    val todayCount by viewModel.todayCount.collectAsStateWithLifecycle()
    val weeklyCheckInStrip by viewModel.weeklyCheckInStrip.collectAsStateWithLifecycle()
    val dailyChallengeSnapshot by viewModel.dailyChallengeSnapshot.collectAsStateWithLifecycle()
    val inkBadges by viewModel.inkBadges.collectAsStateWithLifecycle()

    val isSpeakingDemo by viewModel.audioEngine.isSpeakingDemo.collectAsStateWithLifecycle()
    val isPlayingUserAudio by viewModel.audioEngine.isPlayingUserAudio.collectAsStateWithLifecycle()
    val ttsNotice by viewModel.audioEngine.ttsNotice.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        if (!snackbarMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMessage!!)
            viewModel.consumeSnackbar()
        }
    }

    val pendingMistakeCount = mistakes.count { !it.mastered }
    val unlockedBadgeCount = inkBadges.count { it.unlocked }

    // 1. Full-screen Practice Studio when an item is active
    if (studioState.activeItem != null) {
        PracticeStudioScreen(
            state = studioState,
            isSpeakingDemo = isSpeakingDemo,
            isPlayingUserAudio = isPlayingUserAudio,
            ttsNotice = ttsNotice,
            onBack = { viewModel.closeStudio() },
            onToggleSpeed = { viewModel.toggleDemoSpeed(it) },
            onPlayStandardDemo = { viewModel.playStandardDemo() },
            onPlayUserRecording = { viewModel.playUserRecording() },
            onStartRecording = { viewModel.startRecording() },
            onStopRecording = { viewModel.stopRecordingAndEvaluate() },
            onSelectChar = { viewModel.selectCharDiagnostic(it) },
            onAddToMistakes = { viewModel.addActiveItemToMistakes() },
            onToggleInlineGuideSheet = { viewModel.setShowInlineGuideSheet(it) },
            onNextItem = { viewModel.navigateNextInCategory() }
        )
        return
    }

    // 2. Full-screen Daily Gauntlet Challenge & Ink Badge Gallery
    if (showDailyChallenge) {
        val equippedTitle = InkRewardCatalog.resolveTitle(userProfile.equippedTitleId)
        val equippedSeal = InkRewardCatalog.resolveSeal(userProfile.equippedSealId)
        DailyChallengeScreen(
            snapshot = dailyChallengeSnapshot,
            badges = inkBadges,
            radarScores = radarSummaryPairs,
            equippedTitle = equippedTitle.name,
            equippedSealChars = equippedSeal.sealChars,
            onBack = { viewModel.closeDailyChallenge() },
            onStartStage = { stage -> viewModel.startChallengeStage(stage) },
            onShareFeedback = { msg -> viewModel.showNotice(msg) }
        )
        return
    }

    // 2.5 Full-screen Ink-Jade Reward Shop
    if (showRewardShop) {
        RewardShopScreen(
            userProfile = userProfile,
            unlockedRewardIds = unlockedRewardIds,
            snackbarHostState = snackbarHostState,
            onBack = { viewModel.closeRewardShop() },
            onRedeem = { viewModel.redeemReward(it) },
            onEquip = { viewModel.equipReward(it) }
        )
        return
    }

    // 2.6 Full-screen Category Detail Curriculum Screen
    val activeCategory = activeCategoryDetail
    if (activeCategory != null) {
        CategoryDetailScreen(
            category = activeCategory,
            selectedSubGroup = selectedSubGroup,
            customPhrases = customPhrases,
            customInputState = customInputState,
            bestScoreByItemId = bestScoreByItemId,
            onBack = { viewModel.closeCategoryDetail() },
            onSelectSubGroup = { viewModel.selectSubGroup(it) },
            onOpenPractice = { viewModel.openPracticeStudio(it) },
            onCustomInputChange = { viewModel.updateCustomInput(it) },
            onSubmitCustomPhrase = { viewModel.submitCustomPhrase() },
            onDeleteCustomPhrase = { viewModel.deleteCustomPhrase(it) }
        )
        return
    }

    // 3. Primary Adaptive Tab Shell
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        mainDestinations.forEach { dest ->
                            val selected = dest.tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    DestinationIcon(
                                        dest = dest,
                                        selected = selected,
                                        pendingMistakeCount = pendingMistakeCount
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        mainDestinations.forEach { dest ->
                            val selected = dest.tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    DestinationIcon(
                                        dest = dest,
                                        selected = selected,
                                        pendingMistakeCount = pendingMistakeCount
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)

                    when (currentTab) {
                        MainTab.PRACTICE -> PracticeHomeScreen(
                            customPhrases = customPhrases,
                            userProfile = userProfile,
                            bestScoreByItemId = bestScoreByItemId,
                            dailyChallengeSnapshot = dailyChallengeSnapshot,
                            weeklyCheckInStrip = weeklyCheckInStrip,
                            unlockedRewardIds = unlockedRewardIds,
                            onOpenDailyChallenge = { viewModel.openDailyChallenge() },
                            onStartChallengeStage = { stage -> viewModel.startChallengeStage(stage) },
                            onOpenRewardShop = { viewModel.openRewardShop() },
                            onOpenCategory = { viewModel.openCategoryDetail(it) },
                            modifier = contentModifier
                        )

                        MainTab.ARTICULATION -> ArticulationGuideScreen(
                            selectedGuide = selectedGuide,
                            showConfused = showConfused,
                            onSelectGuide = { viewModel.selectArticulationGuide(it) },
                            onToggleComparison = { viewModel.toggleArticulationComparison(it) },
                            onSpeakExample = { text -> viewModel.playStandardDemo(overrideText = text, slowOverride = true) },
                            onStartMatchingPractice = { viewModel.openPracticeStudio(it) },
                            modifier = contentModifier
                        )

                        MainTab.MISTAKES -> MistakeBookScreen(
                            mistakes = mistakes,
                            filterCategory = mistakeFilter,
                            onSelectFilter = { viewModel.setMistakeFilter(it) },
                            onRetryMistake = { viewModel.openPracticeFromMistake(it) },
                            onToggleMastered = { id, mastered -> viewModel.toggleMistakeMastered(id, mastered) },
                            onRemoveMistake = { viewModel.removeMistake(it) },
                            onGoToPractice = { viewModel.selectTab(MainTab.PRACTICE) },
                            modifier = contentModifier
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            userProfile = userProfile,
                            todayCount = todayCount,
                            overallStats = overallStats,
                            categoryStats = categoryStats,
                            recentRecords = recentRecords,
                            mistakeCount = pendingMistakeCount,
                            unlockedBadgeCount = unlockedBadgeCount,
                            totalBadgeCount = inkBadges.size,
                            onOpenDailyChallenge = { viewModel.openDailyChallenge() },
                            onOpenRewardShop = { viewModel.openRewardShop() },
                            onUpdateDailyGoal = { viewModel.updateDailyGoal(it) },
                            onPracticeCategory = { category ->
                                viewModel.selectTab(MainTab.PRACTICE)
                                viewModel.openCategoryDetail(category)
                            },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationIcon(
    dest: NavDestination,
    selected: Boolean,
    pendingMistakeCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    val label = stringResource(dest.labelRes)
    if (dest.tab == MainTab.MISTAKES && pendingMistakeCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(
                        text = if (pendingMistakeCount > 99) "99+" else "$pendingMistakeCount"
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
