package com.example.data.repository

import com.example.data.curriculum.DailyChallengeEngine
import com.example.data.local.CustomPhraseEntity
import com.example.data.local.DailyChallengeLogEntity
import com.example.data.local.MistakeItemEntity
import com.example.data.local.MoyunDao
import com.example.data.local.PracticeRecordEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.ArticulationGuideId
import com.example.data.model.CustomPhraseAnnotation
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import com.example.data.model.PronunciationEvaluation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class PracticeDataRepository(private val dao: MoyunDao) {

    val recentRecords: Flow<List<PracticeRecordEntity>> = dao.observeRecentRecords()

    val mistakes: Flow<List<MistakeItemEntity>> = dao.observeMistakes()

    val challengeLogs: Flow<List<DailyChallengeLogEntity>> = dao.observeAllChallengeLogs()

    val customPhrases: Flow<List<PracticeItem>> = dao.observeCustomPhrases().map { list ->
        list.map { entity ->
            val guide = ArticulationGuideId.entries.firstOrNull {
                it.name == entity.articulationGuideName
            } ?: ArticulationGuideId.H_VS_F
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
                highlightIndices = detectHighlightIndices(entity.text),
                isCustom = true
            )
        }
    }

    val userProfile: Flow<UserProfileEntity> = dao.observeProfile().map {
        it ?: UserProfileEntity()
    }

    fun observeTodayPracticeCount(): Flow<Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return dao.observeTodayCount(cal.timeInMillis)
    }

    suspend fun saveEvaluation(
        item: PracticeItem,
        evaluation: PronunciationEvaluation
    ) {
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

        // Update existing mistake item if present
        val existingMistake = dao.getMistakeById(item.id)
        if (existingMistake != null) {
            val newBest = maxOf(existingMistake.bestScore, evaluation.overallScore)
            val isNowMastered = existingMistake.mastered || evaluation.overallScore >= 88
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

        // Update streak in profile
        val currentProfile = dao.getProfileOnce() ?: UserProfileEntity()
        val todayKey = formatDayKey(now)
        val yesterdayKey = formatDayKey(now - 86_400_000L)
        val updatedStreak = when (currentProfile.lastPracticeDayKey) {
            todayKey -> maxOf(1, currentProfile.streakDays)
            yesterdayKey -> currentProfile.streakDays + 1
            else -> 1
        }
        dao.upsertProfile(
            currentProfile.copy(
                streakDays = updatedStreak,
                lastPracticeDayKey = todayKey
            )
        )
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
            articulationGuideName = annotation.articulationGuideId.name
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
     * Returns true if this action newly completed all 3 stages for today.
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
        return allCleared && !wasAlreadyCompleted
    }

    private fun formatDayKey(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }

    private fun detectHighlightIndices(text: String): List<Int> {
        val hfChars = setOf(
            '湖', '胡', '花', '红', '灰', '和', '缓', '欢', '呼', '凰', '化', '河', '禾', '晃', '喝', '好', '海', '黑', '画', '话',
            '福', '发', '风', '飞', '放', '氟', '拂', '凤', '粉', '方', '房', '分', '丰', '佛', '服'
        )
        return text.mapIndexedNotNull { index, c -> if (c in hfChars) index else null }
    }
}
