package com.example

import com.example.data.curriculum.DailyChallengeEngine
import com.example.data.local.DailyChallengeLogEntity
import com.example.data.model.PhoneticCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DailyChallengeEngineTest {

    @Test
    fun stagesForDay_isDeterministicAndBalancedAcrossCategories() {
        val first = DailyChallengeEngine.stagesForDay("2026-05-12")
        val second = DailyChallengeEngine.stagesForDay("2026-05-12")

        assertEquals(first.first.id, second.first.id)
        assertEquals(first.second.id, second.second.id)
        assertEquals(first.third.id, second.third.id)
        assertEquals(PhoneticCategory.HF_INITIALS, first.first.category)
        assertEquals(PhoneticCategory.RETROFLEX_NASAL, first.second.category)
        assertEquals(PhoneticCategory.TONES_TWISTERS, first.third.category)
    }

    @Test
    fun buildSnapshot_computesConsecutiveChallengeStreakWithoutPracticeInflation() {
        val now = calendarMillis(2026, Calendar.MAY, 15, 10, 30)
        val day0 = DailyChallengeEngine.todayDayKey(now)
        val day1 = DailyChallengeEngine.todayDayKey(DailyChallengeEngine.previousDayMillis(now))
        val day2 = DailyChallengeEngine.todayDayKey(
            DailyChallengeEngine.previousDayMillis(DailyChallengeEngine.previousDayMillis(now))
        )

        val logs = listOf(
            completedLog(day0, 92, 90, 91),
            completedLog(day1, 86, 88, 84),
            completedLog(day2, 82, 85, 80)
        )

        // Even if casual practiceStreakDays is 20, challengeStreakDays must reflect only challenge logs (3)
        val snapshot = DailyChallengeEngine.buildSnapshot(
            logs = logs,
            practiceStreakDays = 20,
            nowMillis = now
        )

        assertEquals(3, snapshot.challengeStreakDays)
        assertEquals(3, snapshot.totalChallengesCompleted)
        assertTrue(snapshot.isAllCleared)
        assertEquals(91, snapshot.todayAverageScore)
        assertEquals(91, snapshot.bestChallengeAverage)
    }

    @Test
    fun buildSnapshot_resetsStreakWhenGapExists() {
        val now = calendarMillis(2026, Calendar.MAY, 15, 10, 30)
        val twoDaysAgo = DailyChallengeEngine.todayDayKey(
            DailyChallengeEngine.previousDayMillis(DailyChallengeEngine.previousDayMillis(now))
        )

        val snapshot = DailyChallengeEngine.buildSnapshot(
            logs = listOf(completedLog(twoDaysAgo, 88, 88, 88)),
            practiceStreakDays = 10,
            nowMillis = now
        )

        assertEquals(0, snapshot.challengeStreakDays)
        assertEquals(1, snapshot.totalChallengesCompleted)
        assertFalse(snapshot.isAllCleared)
    }

    @Test
    fun evaluateBadges_unlocksExpectedMilestonesAndMasteryBadge() {
        val now = calendarMillis(2026, Calendar.MAY, 15, 10, 30)
        val day0 = DailyChallengeEngine.todayDayKey(now)
        val day1 = DailyChallengeEngine.todayDayKey(DailyChallengeEngine.previousDayMillis(now))
        val day2 = DailyChallengeEngine.todayDayKey(
            DailyChallengeEngine.previousDayMillis(DailyChallengeEngine.previousDayMillis(now))
        )

        val snapshot = DailyChallengeEngine.buildSnapshot(
            logs = listOf(
                completedLog(day0, 90, 92, 91),
                completedLog(day1, 85, 85, 85),
                completedLog(day2, 84, 84, 84)
            ),
            practiceStreakDays = 3,
            nowMillis = now
        )

        val badges = DailyChallengeEngine.evaluateBadges(snapshot).associateBy { it.id }
        assertTrue(badges.getValue("badge_first_ink").unlocked)
        assertTrue(badges.getValue("badge_3_days").unlocked)
        assertFalse(badges.getValue("badge_7_days").unlocked)
        assertTrue(badges.getValue("badge_master_90").unlocked)
    }

    @Test
    fun buildCurrentWeekStrip_returnsSevenDaysMondayToSundayWithAccurateFlags() {
        // 2026-05-15 is a Friday
        val friday = calendarMillis(2026, Calendar.MAY, 15, 10, 30)
        val mondayKey = "2026-05-11"
        val wednesdayKey = "2026-05-13"
        val fridayKey = "2026-05-15"

        val strip = DailyChallengeEngine.buildCurrentWeekStrip(
            practicedDayKeys = setOf(mondayKey, fridayKey),
            completedChallengeDayKeys = setOf(wednesdayKey),
            nowMillis = friday
        )

        assertEquals(7, strip.size)
        assertEquals(listOf("一", "二", "三", "四", "五", "六", "日"), strip.map { it.label })
        assertTrue(strip[0].hasPracticed && !strip[0].isChallengeCleared)
        assertTrue(strip[2].hasPracticed && strip[2].isChallengeCleared)
        assertTrue(strip[4].isToday && strip[4].hasPracticed && !strip[4].isFuture)
        assertTrue(strip[5].isFuture && strip[6].isFuture)
    }

    private fun completedLog(dayKey: String, s1: Int, s2: Int, s3: Int): DailyChallengeLogEntity {
        return DailyChallengeLogEntity(
            dayKey = dayKey,
            stage1ItemId = "hf_01",
            stage2ItemId = "rn_01",
            stage3ItemId = "tt_01",
            stage1Score = s1,
            stage2Score = s2,
            stage3Score = s3,
            completed = true,
            completedAtMillis = 1_000L
        )
    }

    private fun calendarMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            set(year, month, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
