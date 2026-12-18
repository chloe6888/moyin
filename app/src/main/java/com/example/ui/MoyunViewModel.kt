package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioCoachEngine
import com.example.data.ai.PronunciationAiRepository
import com.example.data.ai.SamplePronunciationAiRepository
import com.example.data.local.MoyunDatabase
import com.example.data.curriculum.ChallengeStage
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.curriculum.DailyChallengeEngine
import com.example.data.curriculum.DailyChallengeSnapshot
import com.example.data.curriculum.InkBadge
import com.example.data.curriculum.InkRewardCatalog
import com.example.data.curriculum.WeekDayCheckIn
import com.example.data.local.CategoryStatsRow
import com.example.data.local.MistakeItemEntity
import com.example.data.local.PracticeRecordEntity
import com.example.data.local.PracticeStatsAggregate
import com.example.data.local.UserProfileEntity
import com.example.data.model.ArticulationGuideId
import com.example.data.model.DiagnosticStatus
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import com.example.data.model.PronunciationEvaluation
import com.example.data.repository.PracticeDataRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class MainTab {
    PRACTICE,
    ARTICULATION,
    MISTAKES,
    PROFILE
}

sealed interface StudioPhase {
    data object Ready : StudioPhase
    data object Recording : StudioPhase
    data object Analyzing : StudioPhase
    data class Evaluated(val result: PronunciationEvaluation) : StudioPhase
    data class Error(val message: String) : StudioPhase
}

data class StudioUiState(
    val activeItem: PracticeItem? = null,
    val activeChallengeStage: Int? = null,
    val phase: StudioPhase = StudioPhase.Ready,
    val waveformBars: List<Float> = List(28) { 0.12f },
    val recordingElapsedMs: Long = 0L,
    val lastRecordingFile: File? = null,
    val slowDemoMode: Boolean = false,
    val selectedCharIndex: Int? = null,
    val showInlineGuideSheet: Boolean = false,
    val isAddedToMistakes: Boolean = false
)

data class CustomInputUiState(
    val inputText: String = "",
    val isAnnotating: Boolean = false,
    val errorMessage: String? = null
)

class MoyunViewModel(
    private val repository: PracticeDataRepository,
    private val aiRepository: PronunciationAiRepository,
    val audioEngine: AudioCoachEngine
) : ViewModel() {

    private val _currentTab = MutableStateFlow(MainTab.PRACTICE)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _showDailyChallenge = MutableStateFlow(false)
    val showDailyChallenge: StateFlow<Boolean> = _showDailyChallenge.asStateFlow()

    private val _showRewardShop = MutableStateFlow(false)
    val showRewardShop: StateFlow<Boolean> = _showRewardShop.asStateFlow()

    private val _activeCategoryDetail = MutableStateFlow<PhoneticCategory?>(null)
    val activeCategoryDetail: StateFlow<PhoneticCategory?> = _activeCategoryDetail.asStateFlow()

    private val _selectedCategory = MutableStateFlow(PhoneticCategory.HF_INITIALS)
    val selectedCategory: StateFlow<PhoneticCategory> = _selectedCategory.asStateFlow()

    private val _selectedSubGroup = MutableStateFlow<String?>(null)
    val selectedSubGroup: StateFlow<String?> = _selectedSubGroup.asStateFlow()

    private val _selectedGuide = MutableStateFlow(ArticulationGuideId.H_VS_F)
    val selectedGuide: StateFlow<ArticulationGuideId> = _selectedGuide.asStateFlow()

    private val _showConfusedComparison = MutableStateFlow(false)
    val showConfusedComparison: StateFlow<Boolean> = _showConfusedComparison.asStateFlow()

    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    private val _customInputState = MutableStateFlow(CustomInputUiState())
    val customInputState: StateFlow<CustomInputUiState> = _customInputState.asStateFlow()

    private val _mistakeFilterCategory = MutableStateFlow<PhoneticCategory?>(null)
    val mistakeFilterCategory: StateFlow<PhoneticCategory?> = _mistakeFilterCategory.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _currentDayStartMillis = MutableStateFlow(DailyChallengeEngine.startOfDayMillis())

    val recentRecords: StateFlow<List<PracticeRecordEntity>> = repository.recentRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bestScoreByItemId: StateFlow<Map<String, Int>> = repository.bestScoreByItemId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val overallStats: StateFlow<PracticeStatsAggregate> = repository.overallStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PracticeStatsAggregate())

    val categoryStats: StateFlow<Map<String, CategoryStatsRow>> = repository.categoryStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val radarSummaryPairs: StateFlow<List<Pair<String, Int>>> = combine(
        repository.overallStats,
        repository.categoryStats
    ) { stats, catMap ->
        if (stats.totalCount == 0) {
            listOf("声母" to 80, "韵母" to 82, "声调" to 78, "流利度" to 80, "辨析力" to 76)
        } else {
            val initAvg = (stats.avgInitial ?: 0.0).toInt()
            val finalAvg = (stats.avgFinal ?: 0.0).toInt()
            val toneAvg = (stats.avgTone ?: 0.0).toInt()
            val fluencyAvg = (stats.avgFluency ?: 0.0).toInt()
            val hfRow = catMap[PhoneticCategory.HF_INITIALS.name]
            val rnRow = catMap[PhoneticCategory.RETROFLEX_NASAL.name]
            val contrastCount = (hfRow?.practiceCount ?: 0) + (rnRow?.practiceCount ?: 0)
            val contrastAvg = if (contrastCount > 0) {
                val weightedSum = (hfRow?.avgOverall ?: 0.0) * (hfRow?.practiceCount ?: 0) +
                    (rnRow?.avgOverall ?: 0.0) * (rnRow?.practiceCount ?: 0)
                (weightedSum / contrastCount).toInt()
            } else {
                initAvg
            }
            listOf(
                "声母" to initAvg,
                "韵母" to finalAvg,
                "声调" to toneAvg,
                "流利度" to fluencyAvg,
                "辨析力" to contrastAvg
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        listOf("声母" to 80, "韵母" to 82, "声调" to 78, "流利度" to 80, "辨析力" to 76)
    )

    val mistakes: StateFlow<List<MistakeItemEntity>> = repository.mistakes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customPhrases: StateFlow<List<PracticeItem>> = repository.customPhrases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val unlockedRewardIds: StateFlow<Set<String>> = repository.unlockedRewardIds
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            setOf(InkRewardCatalog.DEFAULT_TITLE_ID, InkRewardCatalog.DEFAULT_SEAL_ID)
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val todayCount: StateFlow<Int> = _currentDayStartMillis
        .flatMapLatest { startOfDay -> repository.observeTodayPracticeCount(startOfDay) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val weeklyCheckInStrip: StateFlow<List<WeekDayCheckIn>> = _currentDayStartMillis
        .flatMapLatest { dayStart ->
            val weekStart = DailyChallengeEngine.startOfWeekMondayMillis(dayStart)
            combine(
                repository.observePracticedDayKeysSince(weekStart),
                repository.challengeLogs
            ) { practicedKeys, logs ->
                val clearedKeys = logs.filter { it.completed }.mapTo(HashSet()) { it.dayKey }
                DailyChallengeEngine.buildCurrentWeekStrip(
                    practicedDayKeys = practicedKeys,
                    completedChallengeDayKeys = clearedKeys,
                    nowMillis = dayStart
                )
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DailyChallengeEngine.buildCurrentWeekStrip(emptySet(), emptySet())
        )

    val dailyChallengeSnapshot: StateFlow<DailyChallengeSnapshot> = combine(
        repository.challengeLogs,
        repository.userProfile,
        _currentDayStartMillis
    ) { logs, profile, dayStartMillis ->
        DailyChallengeEngine.buildSnapshot(logs, profile.streakDays, nowMillis = dayStartMillis)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DailyChallengeEngine.buildSnapshot(emptyList(), 0)
    )

    val inkBadges: StateFlow<List<InkBadge>> = dailyChallengeSnapshot
        .map { snapshot -> DailyChallengeEngine.evaluateBadges(snapshot) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DailyChallengeEngine.evaluateBadges(DailyChallengeEngine.buildSnapshot(emptyList(), 0))
        )

    private var amplitudePollJob: Job? = null

    fun refreshDayIfNeeded(nowMillis: Long = System.currentTimeMillis()) {
        val latestDayStart = DailyChallengeEngine.startOfDayMillis(nowMillis)
        if (_currentDayStartMillis.value != latestDayStart) {
            _currentDayStartMillis.value = latestDayStart
        }
    }

    fun selectTab(tab: MainTab) {
        audioEngine.stopDemo()
        audioEngine.stopPlayback()
        _showDailyChallenge.value = false
        _showRewardShop.value = false
        _activeCategoryDetail.value = null
        _currentTab.value = tab
    }

    fun openDailyChallenge() {
        audioEngine.stopDemo()
        audioEngine.stopPlayback()
        _showRewardShop.value = false
        _showDailyChallenge.value = true
    }

    fun closeDailyChallenge() {
        _showDailyChallenge.value = false
    }

    fun openRewardShop() {
        audioEngine.stopDemo()
        audioEngine.stopPlayback()
        _showDailyChallenge.value = false
        _showRewardShop.value = true
    }

    fun closeRewardShop() {
        _showRewardShop.value = false
    }

    fun openCategoryDetail(category: PhoneticCategory) {
        _selectedCategory.value = category
        _selectedSubGroup.value = null
        _activeCategoryDetail.value = category
    }

    fun closeCategoryDetail() {
        _activeCategoryDetail.value = null
    }

    fun selectCategory(category: PhoneticCategory) {
        _selectedCategory.value = category
        _selectedSubGroup.value = null
    }

    fun selectSubGroup(subGroup: String?) {
        _selectedSubGroup.value = subGroup
    }

    fun selectArticulationGuide(guide: ArticulationGuideId, showConfused: Boolean = false) {
        _selectedGuide.value = guide
        _showConfusedComparison.value = showConfused
    }

    fun toggleArticulationComparison(showConfused: Boolean) {
        _showConfusedComparison.value = showConfused
    }

    fun openPracticeStudio(item: PracticeItem, challengeStageNumber: Int? = null) {
        audioEngine.cancelRecording()
        audioEngine.stopDemo()
        audioEngine.stopPlayback()
        amplitudePollJob?.cancel()

        val alreadyInMistakes = mistakes.value.any { it.itemId == item.id && !it.mastered }
        _studioState.value = StudioUiState(
            activeItem = item,
            activeChallengeStage = challengeStageNumber,
            phase = StudioPhase.Ready,
            isAddedToMistakes = alreadyInMistakes
        )
    }

    fun startChallengeStage(stage: ChallengeStage) {
        openPracticeStudio(stage.item, challengeStageNumber = stage.stageNumber)
    }

    fun openPracticeFromMistake(mistake: MistakeItemEntity) {
        val curated = CuratedCurriculum.findById(mistake.itemId)
        val item = curated ?: PracticeItem(
            id = mistake.itemId,
            text = mistake.text,
            pinyin = mistake.pinyin,
            category = PhoneticCategory.entries.firstOrNull { it.name == mistake.categoryName }
                ?: PhoneticCategory.CUSTOM,
            focusPhoneme = mistake.focusPhoneme,
            contrastPair = "错题重练",
            difficulty = 2,
            tip = mistake.latestDiagnosis,
            articulationGuideId = ArticulationGuideId.entries.firstOrNull {
                it.name == mistake.articulationGuideName
            } ?: ArticulationGuideId.H_VS_F,
            isCustom = mistake.itemId.startsWith("custom_")
        )
        openPracticeStudio(item)
    }

    fun closeStudio() {
        amplitudePollJob?.cancel()
        audioEngine.cancelRecording()
        audioEngine.stopDemo()
        audioEngine.stopPlayback()
        _studioState.value = StudioUiState()
    }

    fun toggleDemoSpeed(slow: Boolean) {
        _studioState.update { it.copy(slowDemoMode = slow) }
    }

    fun playStandardDemo(overrideText: String? = null, slowOverride: Boolean? = null) {
        if (overrideText == null && audioEngine.isSpeakingDemo.value) {
            audioEngine.stopDemo()
            return
        }
        val text = overrideText ?: _studioState.value.activeItem?.text ?: return
        val slow = slowOverride ?: _studioState.value.slowDemoMode
        audioEngine.speakDemo(text, slowMode = slow)
    }

    fun playUserRecording() {
        if (audioEngine.isPlayingUserAudio.value) {
            audioEngine.stopPlayback()
            return
        }
        val file = _studioState.value.lastRecordingFile ?: return
        audioEngine.playUserRecording(file)
    }

    fun startRecording() {
        val startResult = audioEngine.startRecording()
        startResult.onFailure { err ->
            _studioState.update {
                it.copy(phase = StudioPhase.Error("无法启动麦克风录音：${err.localizedMessage ?: "请检查录音权限"}"))
            }
            return
        }

        val startTime = System.currentTimeMillis()
        _studioState.update {
            it.copy(
                phase = StudioPhase.Recording,
                recordingElapsedMs = 0L,
                selectedCharIndex = null,
                waveformBars = List(28) { 0.12f }
            )
        }

        amplitudePollJob?.cancel()
        amplitudePollJob = viewModelScope.launch {
            while (isActive) {
                val amp = audioEngine.pollAmplitudeNormalized()
                val elapsed = System.currentTimeMillis() - startTime
                _studioState.update { state ->
                    val shifted = state.waveformBars.drop(1) + amp
                    state.copy(waveformBars = shifted, recordingElapsedMs = elapsed)
                }
                if (elapsed >= 20_000L) {
                    stopRecordingAndEvaluate()
                    break
                }
                delay(70L)
            }
        }
    }

    fun stopRecordingAndEvaluate() {
        val item = _studioState.value.activeItem ?: return
        val challengeStage = _studioState.value.activeChallengeStage
        amplitudePollJob?.cancel()

        val stopResult = audioEngine.stopRecording()
        val clip = stopResult.getOrElse { err ->
            _studioState.update {
                it.copy(phase = StudioPhase.Error("录音结束异常：${err.localizedMessage ?: "请重试"}"))
            }
            return
        }

        if (clip.durationMs < 450L) {
            _studioState.update {
                it.copy(
                    lastRecordingFile = clip.file,
                    phase = StudioPhase.Error("录音时间过短，请完整朗读词句后再结束录音。")
                )
            }
            return
        }

        _studioState.update {
            it.copy(
                lastRecordingFile = clip.file,
                phase = StudioPhase.Analyzing,
                selectedCharIndex = null
            )
        }

        viewModelScope.launch {
            try {
                val audioBytes = withContext(Dispatchers.IO) {
                    if (clip.file.exists()) clip.file.readBytes() else ByteArray(0)
                }
                val evaluation = aiRepository.evaluatePronunciation(
                    item = item,
                    audioBytes = audioBytes,
                    durationMs = clip.durationMs,
                    peakAmplitude = clip.peakAmplitude
                )
                val earnedPoints = repository.saveEvaluation(item, evaluation)

                // Update daily challenge progress if practicing a stage
                if (challengeStage != null) {
                    val newlyCompletedAll = repository.recordChallengeStageResult(
                        stageNumber = challengeStage,
                        score = evaluation.overallScore
                    )
                    if (newlyCompletedAll) {
                        val totalPoints = earnedPoints + InkRewardCatalog.POINTS_DAILY_CHALLENGE_CLEAR
                        _snackbarMessage.value = "今日三关圆满通关！获得 +$totalPoints 墨玉，已解锁墨韵徽章与打卡海报"
                    } else {
                        _snackbarMessage.value = "第 $challengeStage 关已通关（${evaluation.overallScore} 分）· 墨玉 +$earnedPoints"
                    }
                } else {
                    _snackbarMessage.value = "评测完成（${evaluation.overallScore} 分）· 墨玉 +$earnedPoints"
                }

                val firstIssueIdx = evaluation.charDiagnostics.indexOfFirst {
                    it.status != DiagnosticStatus.ACCURATE
                }.takeIf { it >= 0 }

                val alreadyInMistakes = mistakes.value.any { it.itemId == item.id && !it.mastered }
                _studioState.update {
                    it.copy(
                        phase = StudioPhase.Evaluated(evaluation),
                        selectedCharIndex = firstIssueIdx,
                        isAddedToMistakes = alreadyInMistakes
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _studioState.update {
                    it.copy(phase = StudioPhase.Error("评估失败：${e.localizedMessage ?: "请稍后重试"}"))
                }
            }
        }
    }

    fun selectCharDiagnostic(index: Int) {
        _studioState.update { it.copy(selectedCharIndex = index) }
    }

    fun setShowInlineGuideSheet(show: Boolean) {
        _studioState.update { it.copy(showInlineGuideSheet = show) }
    }

    fun addActiveItemToMistakes() {
        val item = _studioState.value.activeItem ?: return
        val evaluation = (_studioState.value.phase as? StudioPhase.Evaluated)?.result
        viewModelScope.launch {
            repository.addOrUpdateMistake(item, evaluation)
            _studioState.update { it.copy(isAddedToMistakes = true) }
            _snackbarMessage.value = "已收录至弱项错题本，可随时重练巩固"
        }
    }

    fun navigateNextInCategory() {
        val challengeStage = _studioState.value.activeChallengeStage
        if (challengeStage != null) {
            val stages = dailyChallengeSnapshot.value.stages
            val nextStage = stages.firstOrNull { it.stageNumber == challengeStage + 1 }
            if (nextStage != null) {
                openPracticeStudio(nextStage.item, challengeStageNumber = nextStage.stageNumber)
            } else {
                // Finished stage 3 -> return directly to DailyChallengeScreen to view badge & poster!
                closeStudio()
                _showDailyChallenge.value = true
            }
            return
        }

        val current = _studioState.value.activeItem ?: return
        val list = if (current.category == PhoneticCategory.CUSTOM) {
            customPhrases.value
        } else {
            CuratedCurriculum.itemsForCategory(current.category)
        }
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == current.id }
        val nextItem = list[(currentIdx + 1) % list.size]
        openPracticeStudio(nextItem)
    }

    // Custom phrases
    fun updateCustomInput(text: String) {
        _customInputState.update { it.copy(inputText = text, errorMessage = null) }
    }

    fun submitCustomPhrase() {
        val raw = _customInputState.value.inputText.trim()
        if (raw.length < 2) {
            _customInputState.update { it.copy(errorMessage = "请输入至少 2 个字的中文词句") }
            return
        }
        if (raw.length > 48) {
            _customInputState.update { it.copy(errorMessage = "单次测评词句请控制在 48 字以内") }
            return
        }

        viewModelScope.launch {
            _customInputState.update { it.copy(isAnnotating = true, errorMessage = null) }
            try {
                val annotation = aiRepository.annotateCustomPhrase(raw)
                val savedItem = repository.saveCustomPhrase(annotation)
                _customInputState.value = CustomInputUiState()
                openPracticeStudio(savedItem)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _customInputState.update {
                    it.copy(
                        isAnnotating = false,
                        errorMessage = "注音失败：${e.localizedMessage ?: "请重试"}"
                    )
                }
            }
        }
    }

    fun deleteCustomPhrase(id: String) {
        viewModelScope.launch {
            repository.deleteCustomPhrase(id)
            _snackbarMessage.value = "已移除自定义词句"
        }
    }

    // Mistake notebook actions
    fun setMistakeFilter(category: PhoneticCategory?) {
        _mistakeFilterCategory.value = category
    }

    fun toggleMistakeMastered(itemId: String, mastered: Boolean) {
        viewModelScope.launch {
            repository.setMistakeMastered(itemId, mastered)
            _snackbarMessage.value = if (mastered) "已标记为攻克！" else "已恢复至待攻克列表"
        }
    }

    fun removeMistake(itemId: String) {
        viewModelScope.launch {
            repository.removeMistake(itemId)
            _snackbarMessage.value = "已从错题本移除"
        }
    }

    // Profile actions
    fun updateDailyGoal(goal: Int) {
        viewModelScope.launch {
            repository.updateDailyGoal(goal)
            _snackbarMessage.value = "每日练声目标已更新为 $goal 句"
        }
    }

    fun redeemReward(rewardId: String) {
        viewModelScope.launch {
            val result = repository.redeemReward(rewardId)
            result.onSuccess { reward ->
                _snackbarMessage.value = "已兑换并佩戴「${reward.name}」！"
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "兑换失败，请重试"
            }
        }
    }

    fun equipReward(rewardId: String) {
        viewModelScope.launch {
            val result = repository.equipReward(rewardId)
            result.onSuccess { reward ->
                _snackbarMessage.value = "已佩戴「${reward.name}」"
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "佩戴失败，请重试"
            }
        }
    }

    fun showNotice(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        amplitudePollJob?.cancel()
        audioEngine.release()
    }

    companion object {
        /**
         * Lazily creates dependencies inside [ViewModelProvider.Factory.create] so configuration
         * changes do not instantiate duplicate [AudioCoachEngine] / TextToSpeech instances.
         */
        fun factory(appContext: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val safeAppContext = appContext.applicationContext
                val db = MoyunDatabase.getInstance(safeAppContext)
                return MoyunViewModel(
                    repository = PracticeDataRepository(db.moyunDao()),
                    aiRepository = SamplePronunciationAiRepository(),
                    audioEngine = AudioCoachEngine(safeAppContext)
                ) as T
            }
        }

        fun factory(
            repository: PracticeDataRepository,
            aiRepository: PronunciationAiRepository,
            audioEngine: AudioCoachEngine
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MoyunViewModel(repository, aiRepository, audioEngine) as T
            }
        }
    }
}
