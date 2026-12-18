package com.example.data.repository

import com.example.data.curriculum.DailyChallengeEngine
import com.example.data.curriculum.InkRewardCatalog
import com.example.data.curriculum.InkRewardItem
import com.example.data.curriculum.RewardKind
import com.example.data.local.CategoryStatsRow
import com.example.data.local.CustomPhraseEntity
import com.example.data.local.DailyChallengeLogEntity
import com.example.data.local.MistakeItemEntity
import com.example.data.local.MoyunDao
import com.example.data.local.PracticeRecordEntity
import com.example.data.local.PracticeStatsAggregate
import com.example.data.local.UnlockedRewardEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.ArticulationGuideId
import com.example.data.model.CustomPhraseAnnotation
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import com.example.data.model.PronunciationEvaluation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import java.util.UUID

class PracticeDataRepository(private val dao: MoyunDao) {

    val recentRecords: Flow<List<PracticeRecordEntity>> = dao.observeRecentRecords()

    val bestScoreByItemId: Flow<Map<String, Int>> = dao.observeBestScoreByItem().map { rows ->
        rows.associate { it.itemId to it.bestScore }
    }

    val overallStats: Flow<PracticeStatsAggregate> = dao.observeOverallStats()

    val categoryStats: Flow<Map<String, CategoryStatsRow>> = dao.observeCategoryStats().map { rows ->
        rows.associateBy { it.categoryName }
    }

    val mistakes: Flow<List<MistakeItemEntity>> = dao.observeMistakes()

    val challengeLogs: Flow<List<DailyChallengeLogEntity>> = dao.observeAllChallengeLogs()

    val customPhrases: Flow<List<PracticeItem>> = dao.observeCustomPhrases().map { list ->
        list.map { entity ->
            val guide = ArticulationGuideId.entries.firstOrNull {
                it.name == entity.articulationGuideName
            } ?: ArticulationGuideId.H_VS_F
            val storedHighlights = parseHighlightIndices(entity.highlightIndicesCsv)
            PracticeItem(
                id = entity.id,
                text = entity.text,
                pinyin = entity.pinyin,
                category = PhoneticCategory.CUSTOM,
                focusPhoneme = entity.focusTag,
                contrastPair = "自定义自由测评",
                difficulty = 2,
                tip = entity.tip,
                articulationGuideId = guide,
                highlightIndices = storedHighlights.ifEmpty {
                    inferHighlightIndices(entity.text, entity.pinyin, guide)
                },
                isCustom = true
            )
        }
    }

    val userProfile: Flow<UserProfileEntity> = dao.observeProfile().map {
        it ?: UserProfileEntity()
    }

    val unlockedRewardIds: Flow<Set<String>> = dao.observeUnlockedRewards().map { rows ->
        buildSet {
            add(InkRewardCatalog.DEFAULT_TITLE_ID)
            add(InkRewardCatalog.DEFAULT_SEAL_ID)
            rows.forEach { add(it.rewardId) }
        }
    }

    fun observeTodayPracticeCount(
        startOfDayMillis: Long = DailyChallengeEngine.startOfDayMillis()
    ): Flow<Int> {
        return dao.observeTodayCount(startOfDayMillis)
    }

    fun observePracticedDayKeysSince(sinceMillis: Long): Flow<Set<String>> {
        return dao.observePracticeTimestampsSince(sinceMillis).map { timestamps ->
            timestamps.mapTo(HashSet()) { DailyChallengeEngine.todayDayKey(it) }
        }
    }

    /**
     * Persists the evaluation result, updates mistake mastery & streak, and awards ink-jade points.
     * Returns the total ink-jade points earned from this practice.
     */
    suspend fun saveEvaluation(
        item: PracticeItem,
        evaluation: PronunciationEvaluation
    ): Int {
        val now = System.currentTimeMillis()
        dao.insertRecord(
            PracticeRecordEntity(
                itemId = item.id,
                text = item.text,
                pinyin = item.pinyin,
                categoryName = item.category.name,
                focusPhoneme = item.focusPhoneme,
                overallScore = evaluation.overallScore,
                initialScore = evaluation.initialScore,
                finalScore = evaluation.finalScore,
                toneScore = evaluation.toneScore,
                fluencyScore = evaluation.fluencyScore,
                summaryFeedback = evaluation.summaryFeedback,
                timestampMillis = now
            )
        )

        var earnedPoints = InkRewardCatalog.POINTS_PER_PRACTICE
        if (evaluation.overallScore >= 90) {
            earnedPoints += InkRewardCatalog.POINTS_HIGH_SCORE_BONUS
        }

        // Update existing mistake item if present
        val existingMistake = dao.getMistakeById(item.id)
        if (existingMistake != null) {
            val newBest = maxOf(existingMistake.bestScore, evaluation.overallScore)
            val isNowMastered = existingMistake.mastered || evaluation.overallScore >= 88
            if (!existingMistake.mastered && isNowMastered) {
                earnedPoints += InkRewardCatalog.POINTS_MISTAKE_MASTERED
            }
            dao.upsertMistake(
                existingMistake.copy(
                    latestScore = evaluation.overallScore,
                    bestScore = newBest,
                    practiceCount = existingMistake.practiceCount + 1,
                    latestDiagnosis = evaluation.summaryFeedback,
                    mastered = isNowMastered,
                    updatedAtMillis = now
                )
            )
        }

        // Update streak and ink-jade balance in profile using DST-safe calendar day arithmetic
        val currentProfile = dao.getProfileOnce() ?: UserProfileEntity()
        val todayKey = DailyChallengeEngine.todayDayKey(now)
        val yesterdayKey = DailyChallengeEngine.todayDayKey(DailyChallengeEngine.previousDayMillis(now))
        val updatedStreak = when (currentProfile.lastPracticeDayKey) {
            todayKey -> maxOf(1, currentProfile.streakDays)
            yesterdayKey -> currentProfile.streakDays + 1
            else -> 1
        }
        dao.upsertProfile(
            currentProfile.copy(
                streakDays = updatedStreak,
                lastPracticeDayKey = todayKey,
                inkJadePoints = currentProfile.inkJadePoints + earnedPoints
            )
        )
        return earnedPoints
    }

    suspend fun addOrUpdateMistake(
        item: PracticeItem,
        evaluation: PronunciationEvaluation?
    ) {
        val now = System.currentTimeMillis()
        val existing = dao.getMistakeById(item.id)
        val score = evaluation?.overallScore ?: existing?.latestScore ?: 72
        val diagnosis = evaluation?.summaryFeedback ?: item.tip
        dao.upsertMistake(
            MistakeItemEntity(
                itemId = item.id,
                text = item.text,
                pinyin = item.pinyin,
                categoryName = item.category.name,
                focusPhoneme = item.focusPhoneme,
                articulationGuideName = item.articulationGuideId.name,
                latestScore = score,
                bestScore = maxOf(existing?.bestScore ?: 0, score),
                practiceCount = (existing?.practiceCount ?: 0) + 1,
                latestDiagnosis = diagnosis,
                mastered = false,
                updatedAtMillis = now
            )
        )
    }

    suspend fun setMistakeMastered(itemId: String, mastered: Boolean) {
        dao.updateMistakeMastered(itemId, mastered)
    }

    suspend fun removeMistake(itemId: String) {
        dao.deleteMistake(itemId)
    }

    suspend fun saveCustomPhrase(annotation: CustomPhraseAnnotation): PracticeItem {
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val entity = CustomPhraseEntity(
            id = id,
            text = annotation.text,
            pinyin = annotation.pinyin,
            focusTag = annotation.focusTag,
            tip = annotation.tip,
            articulationGuideName = annotation.articulationGuideId.name,
            highlightIndicesCsv = annotation.highlightIndices.joinToString(",")
        )
        dao.insertCustomPhrase(entity)
        return PracticeItem(
            id = id,
            text = annotation.text,
            pinyin = annotation.pinyin,
            category = PhoneticCategory.CUSTOM,
            focusPhoneme = annotation.focusTag,
            contrastPair = "自定义自由测评",
            difficulty = 2,
            tip = annotation.tip,
            articulationGuideId = annotation.articulationGuideId,
            highlightIndices = annotation.highlightIndices,
            isCustom = true
        )
    }

    suspend fun deleteCustomPhrase(id: String) {
        dao.deleteCustomPhrase(id)
    }

    suspend fun updateDailyGoal(goal: Int) {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(profile.copy(dailyGoal = goal.coerceIn(1, 30)))
    }

    /**
     * Records a stage score for today's 3-stage gauntlet.
     * Awards bonus ink-jade points and returns true if this action newly completed all 3 stages for today.
     */
    suspend fun recordChallengeStageResult(stageNumber: Int, score: Int): Boolean {
        val now = System.currentTimeMillis()
        val dayKey = DailyChallengeEngine.todayDayKey(now)
        val (s1, s2, s3) = DailyChallengeEngine.stagesForDay(dayKey)
        val existing = dao.getChallengeLogOnce(dayKey) ?: DailyChallengeLogEntity(
            dayKey = dayKey,
            stage1ItemId = s1.id,
            stage2ItemId = s2.id,
            stage3ItemId = s3.id
        )
        val wasAlreadyCompleted = existing.completed
        val updated = when (stageNumber) {
            1 -> existing.copy(stage1Score = maxOf(existing.stage1Score, score))
            2 -> existing.copy(stage2Score = maxOf(existing.stage2Score, score))
            3 -> existing.copy(stage3Score = maxOf(existing.stage3Score, score))
            else -> existing
        }
        val allCleared = updated.stage1Score >= 0 && updated.stage2Score >= 0 && updated.stage3Score >= 0
        val finalLog = updated.copy(
            completed = allCleared,
            completedAtMillis = if (allCleared && updated.completedAtMillis == 0L) now else updated.completedAtMillis
        )
        dao.upsertChallengeLog(finalLog)
        val newlyCompleted = allCleared && !wasAlreadyCompleted
        if (newlyCompleted) {
            val profile = dao.getProfileOnce() ?: UserProfileEntity()
            dao.upsertProfile(
                profile.copy(inkJadePoints = profile.inkJadePoints + InkRewardCatalog.POINTS_DAILY_CHALLENGE_CLEAR)
            )
        }
        return newlyCompleted
    }

    suspend fun redeemReward(rewardId: String): Result<InkRewardItem> {
        val reward = InkRewardCatalog.findById(rewardId)
            ?: return Result.failure(IllegalArgumentException("未找到该兑礼项"))
        if (reward.isDefault || dao.getUnlockedRewardOnce(rewardId) != null) {
            return equipReward(rewardId)
        }
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        if (profile.inkJadePoints < reward.cost) {
            val shortage = reward.cost - profile.inkJadePoints
            return Result.failure(IllegalStateException("墨玉不足，还差 $shortage 墨玉"))
        }
        dao.insertUnlockedReward(UnlockedRewardEntity(rewardId = reward.id))
        val updatedProfile = when (reward.kind) {
            RewardKind.TITLE -> profile.copy(
                inkJadePoints = profile.inkJadePoints - reward.cost,
                equippedTitleId = reward.id
            )
            RewardKind.SEAL -> profile.copy(
                inkJadePoints = profile.inkJadePoints - reward.cost,
                equippedSealId = reward.id
            )
        }
        dao.upsertProfile(updatedProfile)
        return Result.success(reward)
    }

    suspend fun equipReward(rewardId: String): Result<InkRewardItem> {
        val reward = InkRewardCatalog.findById(rewardId)
            ?: return Result.failure(IllegalArgumentException("未找到该兑礼项"))
        val isOwned = reward.isDefault || dao.getUnlockedRewardOnce(rewardId) != null
        if (!isOwned) {
            return Result.failure(IllegalStateException("尚未兑换「${reward.name}」"))
        }
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        val updatedProfile = when (reward.kind) {
            RewardKind.TITLE -> profile.copy(equippedTitleId = reward.id)
            RewardKind.SEAL -> profile.copy(equippedSealId = reward.id)
        }
        dao.upsertProfile(updatedProfile)
        return Result.success(reward)
    }

    private fun parseHighlightIndices(csv: String): List<Int> {
        if (csv.isBlank()) return emptyList()
        return csv.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    private fun inferHighlightIndices(
        text: String,
        pinyin: String,
        guide: ArticulationGuideId
    ): List<Int> {
        val tokens = pinyin
            .replace(",", " ")
            .replace("，", " ")
            .replace("·", " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        if (tokens.isEmpty() || guide == ArticulationGuideId.FOUR_TONES) return emptyList()

        val result = mutableListOf<Int>()
        var tokenIdx = 0
        text.forEachIndexed { charIdx, ch ->
            if (ch in '\u4E00'..'\u9FFF') {
                val py = tokens.getOrNull(tokenIdx)?.lowercase(Locale.ROOT) ?: ""
                tokenIdx++
                val match = when (guide) {
                    ArticulationGuideId.H_VS_F -> py.startsWith("h") || py.startsWith("f")
                    ArticulationGuideId.Z_VS_ZH -> py.startsWith("zh") || py.startsWith("ch") ||
                        py.startsWith("sh") || py.startsWith("z") || py.startsWith("c") || py.startsWith("s")
                    ArticulationGuideId.N_VS_L -> py.startsWith("n") || py.startsWith("l")
                    ArticulationGuideId.IN_VS_ING -> py.endsWith("ng") || py.endsWith("in") || py.endsWith("en")
                    ArticulationGuideId.FOUR_TONES -> false
                }
                if (match) result.add(charIdx)
            }
        }
        return result
    }
}
