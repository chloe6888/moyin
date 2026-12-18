package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.curriculum.InkRewardCatalog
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

    @Test
    fun inkJadePoints_andRewardRedemption_workEndToEnd() = runTest {
        val item = CuratedCurriculum.allItems.first()

        // 1. Practice >= 90 earns 10 + 5 = 15 points
        val earned1 = repository.saveEvaluation(item, fakeEvaluation(overall = 92))
        assertEquals(15, earned1)

        // 2. Completing all 3 daily stages awards +50 points -> total 65 points
        repository.recordChallengeStageResult(1, 85)
        repository.recordChallengeStageResult(2, 86)
        repository.recordChallengeStageResult(3, 90)
        assertEquals(65, repository.userProfile.first().inkJadePoints)

        // 3. Cannot redeem an 80-point seal yet
        val failResult = repository.redeemReward("seal_qingyin")
        assertTrue(failResult.isFailure)

        // 4. Can redeem a 60-point title ("润墨书生"), deducting to 5 points and auto-equipping
        val redeemResult = repository.redeemReward("title_runmo")
        assertTrue(redeemResult.isSuccess)
        val profileAfterRedeem = repository.userProfile.first()
        assertEquals(5, profileAfterRedeem.inkJadePoints)
        assertEquals("title_runmo", profileAfterRedeem.equippedTitleId)
        assertTrue("title_runmo" in repository.unlockedRewardIds.first())

        // 5. Can switch back to default title without spending points
        val equipDefault = repository.equipReward(InkRewardCatalog.DEFAULT_TITLE_ID)
        assertTrue(equipDefault.isSuccess)
        assertEquals(InkRewardCatalog.DEFAULT_TITLE_ID, repository.userProfile.first().equippedTitleId)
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
