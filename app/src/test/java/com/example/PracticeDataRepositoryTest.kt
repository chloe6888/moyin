package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.local.MoyunDatabase
import com.example.data.model.ArticulationGuideId
import com.example.data.model.CustomPhraseAnnotation
import com.example.data.model.PhoneticCategory
import com.example.data.model.PronunciationEvaluation
import com.example.data.repository.PracticeDataRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PracticeDataRepositoryTest {

    private lateinit var db: MoyunDatabase
    private lateinit var repository: PracticeDataRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MoyunDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = PracticeDataRepository(db.moyunDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun aggregateStats_andBestScores_areNotTruncatedAt60Records() = runTest {
        val firstItem = CuratedCurriculum.allItems.first()
        val otherItem = CuratedCurriculum.allItems[1]

        // Insert 1 high-score record for firstItem first
        repository.saveEvaluation(firstItem, fakeEvaluation(overall = 94, initial = 92, finalScore = 95, tone = 93, fluency = 96))

        // Insert 64 subsequent records for otherItem (total 65 > 60 recent limit)
        repeat(64) {
            repository.saveEvaluation(otherItem, fakeEvaluation(overall = 80, initial = 80, finalScore = 80, tone = 80, fluency = 80))
        }

        val overallStats = repository.overallStats.first()
        val bestScores = repository.bestScoreByItemId.first()
        val recentRecords = repository.recentRecords.first()

        assertEquals(60, recentRecords.size)
        assertEquals(65, overallStats.totalCount)
        assertEquals(94, bestScores[firstItem.id])
        assertEquals(80, bestScores[otherItem.id])
    }

    @Test
    fun customPhrase_persistsAndRestoresHighlightIndices() = runTest {
        val annotation = CustomPhraseAnnotation(
            text = "知道资助",
            pinyin = "zhī dào zī zhù",
            focusTag = "平翘舌关注",
            tip = "注意平翘舌切换",
            articulationGuideId = ArticulationGuideId.Z_VS_ZH,
            highlightIndices = listOf(0, 2, 3)
        )

        repository.saveCustomPhrase(annotation)
        val loaded = repository.customPhrases.first()

        assertEquals(1, loaded.size)
        assertEquals(listOf(0, 2, 3), loaded.first().highlightIndices)
        assertEquals(ArticulationGuideId.Z_VS_ZH, loaded.first().articulationGuideId)
    }

    @Test
    fun mistakeItem_autoMarksMasteredWhenRepracticedAtOrAbove88() = runTest {
        val item = CuratedCurriculum.itemsForCategory(PhoneticCategory.HF_INITIALS).first()
        repository.addOrUpdateMistake(item, fakeEvaluation(overall = 75))

        val initialMistake = repository.mistakes.first().first()
        assertFalse(initialMistake.mastered)

        repository.saveEvaluation(item, fakeEvaluation(overall = 89))
        val updatedMistake = repository.mistakes.first().first()

        assertTrue(updatedMistake.mastered)
        assertEquals(89, updatedMistake.bestScore)
    }

    @Test
    fun dailyChallenge_returnsNewlyCompletedOnlyOnThirdStageClear() = runTest {
        assertFalse(repository.recordChallengeStageResult(1, 84))
        assertFalse(repository.recordChallengeStageResult(2, 86))
        assertTrue(repository.recordChallengeStageResult(3, 91))
        // Repeating a stage on the same day should not trigger "newly completed" again
        assertFalse(repository.recordChallengeStageResult(3, 95))
    }

    private fun fakeEvaluation(
        overall: Int,
        initial: Int = overall,
        finalScore: Int = overall,
        tone: Int = overall,
        fluency: Int = overall
    ): PronunciationEvaluation {
        return PronunciationEvaluation(
            overallScore = overall,
            initialScore = initial,
            finalScore = finalScore,
            toneScore = tone,
            fluencyScore = fluency,
            sealTitle = "微瑕可塑",
            summaryFeedback = "测试反馈",
            articulationTip = "测试建议",
            charDiagnostics = emptyList(),
            suggestedForMistakeBook = overall < 86
        )
    }
}
