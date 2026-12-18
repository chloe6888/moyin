package com.example

import com.example.data.ai.SamplePronunciationAiRepository
import com.example.data.curriculum.CuratedCurriculum
import com.example.data.model.ArticulationGuideId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SamplePronunciationAiRepositoryTest {

    private val aiRepository = SamplePronunciationAiRepository()

    @Test
    fun annotateCustomPhrase_detectsHfFocusAndHighlightsCorrectIndices() = runTest {
        val result = aiRepository.annotateCustomPhrase("湖畔春风拂红花")

        assertEquals(ArticulationGuideId.H_VS_F, result.articulationGuideId)
        assertEquals("h / f 重点", result.focusTag)
        // 湖(0), 风(3), 拂(4), 红(5), 花(6)
        assertEquals(listOf(0, 3, 4, 5, 6), result.highlightIndices)
        assertTrue(result.pinyin.contains("hú"))
        assertTrue(result.pinyin.contains("fēng"))
    }

    @Test
    fun annotateCustomPhrase_preservesToneMarksForFixedDictionaryEntries() = runTest {
        val result = aiRepository.annotateCustomPhrase("征程白害")

        assertTrue(result.pinyin.contains("zhēng"))
        assertTrue(result.pinyin.contains("chéng"))
        assertTrue(result.pinyin.contains("bái"))
        assertTrue(result.pinyin.contains("hài"))
    }

    @Test
    fun evaluatePronunciation_returnsBoundedScoresAndCharDiagnostics() = runTest {
        val item = CuratedCurriculum.allItems.first()
        val evaluation = aiRepository.evaluatePronunciation(
            item = item,
            audioBytes = ByteArray(4096) { 1 },
            durationMs = 2400L,
            peakAmplitude = 5000
        )

        assertTrue(evaluation.overallScore in 62..95)
        assertTrue(evaluation.initialScore in 60..96)
        assertTrue(evaluation.finalScore in 65..97)
        assertTrue(evaluation.toneScore in 62..96)
        assertTrue(evaluation.fluencyScore in 62..96)
        assertTrue(evaluation.charDiagnostics.isNotEmpty())
        assertTrue(evaluation.sealTitle.isNotBlank())
    }
}
