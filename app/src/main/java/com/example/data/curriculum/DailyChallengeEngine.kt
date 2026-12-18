package com.example.data.curriculum

import com.example.data.local.DailyChallengeLogEntity
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class ChallengeStage(
    val stageNumber: Int,
    val stageTitle: String,
    val stageSubtitle: String,
    val item: PracticeItem,
    val score: Int?
) {
    val isCleared: Boolean get() = score != null && score >= 0
}

data class DailyChallengeSnapshot(
    val dayKey: String,
    val displayDate: String,
    val stages: List<ChallengeStage>,
    val challengeStreakDays: Int,
    val totalChallengesCompleted: Int,
    val bestChallengeAverage: Int
) {
    val clearedCount: Int get() = stages.count { it.isCleared }
    val isAllCleared: Boolean get() = stages.isNotEmpty() && clearedCount == stages.size
    val todayAverageScore: Int
        get() {
            val scores = stages.mapNotNull { it.score }
            return if (scores.isEmpty()) 0 else scores.average().toInt()
        }
}

enum class InkBadgeAccent {
    VERMILION,
    INDIGO,
    JADE,
    OCHRE,
    CRIMSON_GOLD
}

data class InkBadge(
    val id: String,
    val title: String,
    val sealChars: String,
    val subtitle: String,
    val unlockRequirement: String,
    val requiredDays: Int,
    val requiresMasteryScore: Boolean = false,
    val accent: InkBadgeAccent,
    val unlocked: Boolean = false,
    val currentProgress: Int = 0,
    val targetProgress: Int = 1
)

data class WeekDayCheckIn(
    val dayKey: String,
    val label: String,
    val isToday: Boolean,
    val isFuture: Boolean,
    val hasPracticed: Boolean,
    val isChallengeCleared: Boolean
)

object DailyChallengeEngine {

    fun todayDayKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun startOfDayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun previousDayMillis(referenceMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = referenceMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis
    }

    fun startOfWeekMondayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = startOfDayMillis(nowMillis)
            val dow = get(Calendar.DAY_OF_WEEK)
            val daysFromMonday = when (dow) {
                Calendar.SUNDAY -> 6
                else -> dow - Calendar.MONDAY
            }
            add(Calendar.DAY_OF_YEAR, -daysFromMonday)
        }.timeInMillis
    }

    fun buildCurrentWeekStrip(
        practicedDayKeys: Set<String>,
        completedChallengeDayKeys: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<WeekDayCheckIn> {
        val labels = listOf("一", "二", "三", "四", "五", "六", "日")
        val todayStart = startOfDayMillis(nowMillis)
        val todayKey = todayDayKey(todayStart)
        val mondayCal = Calendar.getInstance().apply {
            timeInMillis = startOfWeekMondayMillis(nowMillis)
        }
        return labels.mapIndexed { offset, label ->
            val dayCal = (mondayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val dayMillis = dayCal.timeInMillis
            val key = todayDayKey(dayMillis)
            val cleared = key in completedChallengeDayKeys
            WeekDayCheckIn(
                dayKey = key,
                label = label,
                isToday = key == todayKey,
                isFuture = dayMillis > todayStart,
                hasPracticed = cleared || key in practicedDayKeys,
                isChallengeCleared = cleared
            )
        }
    }

    fun formatDisplayDate(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy年M月d日 EEEE", Locale.SIMPLIFIED_CHINESE).format(Date(nowMillis))

    /**
     * Deterministically selects 3 balanced stages for any calendar day:
     * Stage 1: h/f initial contrast
     * Stage 2: retroflex / nasal contrast
     * Stage 3: tones & tongue twister finale
     */
    fun stagesForDay(dayKey: String): Triple<PracticeItem, PracticeItem, PracticeItem> {
        val hfList = CuratedCurriculum.itemsForCategory(PhoneticCategory.HF_INITIALS)
        val rnList = CuratedCurriculum.itemsForCategory(PhoneticCategory.RETROFLEX_NASAL)
        val ttList = CuratedCurriculum.itemsForCategory(PhoneticCategory.TONES_TWISTERS)

        val seed = abs(dayKey.hashCode())
        val s1 = hfList[seed % hfList.size]
        val s2 = rnList[(seed / 3 + 5) % rnList.size]
        val s3 = ttList[(seed / 7 + 9) % ttList.size]
        return Triple(s1, s2, s3)
    }

    fun buildSnapshot(
        logs: List<DailyChallengeLogEntity>,
        practiceStreakDays: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyChallengeSnapshot {
        val dayKey = todayDayKey(nowMillis)
        val (s1, s2, s3) = stagesForDay(dayKey)
        val todayLog = logs.firstOrNull { it.dayKey == dayKey }

        val stages = listOf(
            ChallengeStage(
                stageNumber = 1,
                stageTitle = "第一关 · 辨音开声",
                stageSubtitle = "h/f 易混声母精准起音",
                item = s1,
                score = todayLog?.stage1Score?.takeIf { it >= 0 }
            ),
            ChallengeStage(
                stageNumber = 2,
                stageTitle = "第二关 · 声韵精练",
                stageSubtitle = "平翘舌与鼻边音稳健切换",
                item = s2,
                score = todayLog?.stage2Score?.takeIf { it >= 0 }
            ),
            ChallengeStage(
                stageNumber = 3,
                stageTitle = "第三关 · 绕口终试",
                stageSubtitle = "四声调值与语流绕口令挑战",
                item = s3,
                score = todayLog?.stage3Score?.takeIf { it >= 0 }
            )
        )

        val completedLogs = logs.filter { it.completed }
        val challengeStreak = computeConsecutiveDayStreak(completedLogs.map { it.dayKey }.toSet(), nowMillis)

        val bestAvg = completedLogs.maxOfOrNull { log ->
            val scores = listOf(log.stage1Score, log.stage2Score, log.stage3Score).filter { it >= 0 }
            if (scores.isEmpty()) 0 else scores.average().toInt()
        } ?: 0

        return DailyChallengeSnapshot(
            dayKey = dayKey,
            displayDate = formatDisplayDate(nowMillis),
            stages = stages,
            challengeStreakDays = challengeStreak,
            totalChallengesCompleted = completedLogs.size,
            bestChallengeAverage = bestAvg
        )
    }

    fun evaluateBadges(snapshot: DailyChallengeSnapshot): List<InkBadge> {
        val streak = snapshot.challengeStreakDays
        val total = snapshot.totalChallengesCompleted
        val bestAvg = maxOf(snapshot.bestChallengeAverage, if (snapshot.isAllCleared) snapshot.todayAverageScore else 0)

        return listOf(
            InkBadge(
                id = "badge_first_ink",
                title = "初试啼声",
                sealChars = "初试啼声",
                subtitle = "完成首次每日三关闯关打卡",
                unlockRequirement = "累计通关 1 次",
                requiredDays = 1,
                accent = InkBadgeAccent.VERMILION,
                unlocked = total >= 1 || snapshot.isAllCleared,
                currentProgress = minOf(total, 1),
                targetProgress = 1
            ),
            InkBadge(
                id = "badge_3_days",
                title = "三日润墨",
                sealChars = "三日润墨",
                subtitle = "连续 3 天完成每日拼音绕口令闯关",
                unlockRequirement = "连续打卡 3 天",
                requiredDays = 3,
                accent = InkBadgeAccent.INDIGO,
                unlocked = streak >= 3,
                currentProgress = minOf(streak, 3),
                targetProgress = 3
            ),
            InkBadge(
                id = "badge_7_days",
                title = "七日清音",
                sealChars = "七日清音",
                subtitle = "连续 7 天坚持吐纳练声，吐字愈发清亮",
                unlockRequirement = "连续打卡 7 天",
                requiredDays = 7,
                accent = InkBadgeAccent.JADE,
                unlocked = streak >= 7,
                currentProgress = minOf(streak, 7),
                targetProgress = 7
            ),
            InkBadge(
                id = "badge_14_days",
                title = "半月琢玉",
                sealChars = "半月琢玉",
                subtitle = "连续 14 天打磨声韵，肌肉记忆稳固成型",
                unlockRequirement = "连续打卡 14 天",
                requiredDays = 14,
                accent = InkBadgeAccent.OCHRE,
                unlocked = streak >= 14,
                currentProgress = minOf(streak, 14),
                targetProgress = 14
            ),
            InkBadge(
                id = "badge_30_days",
                title = "三十成章",
                sealChars = "三十成章",
                subtitle = "连续 30 天墨韵正音，出口成章气韵自华",
                unlockRequirement = "连续打卡 30 天",
                requiredDays = 30,
                accent = InkBadgeAccent.CRIMSON_GOLD,
                unlocked = streak >= 30,
                currentProgress = minOf(streak, 30),
                targetProgress = 30
            ),
            InkBadge(
                id = "badge_master_90",
                title = "字正腔圆",
                sealChars = "字正腔圆",
                subtitle = "单次每日三关闯关综合均分达到 90 分及以上",
                unlockRequirement = "闯关均分 ≥ 90",
                requiredDays = 0,
                requiresMasteryScore = true,
                accent = InkBadgeAccent.VERMILION,
                unlocked = bestAvg >= 90,
                currentProgress = minOf(bestAvg, 90),
                targetProgress = 90
            )
        )
    }

    private fun computeConsecutiveDayStreak(completedDayKeys: Set<String>, nowMillis: Long): Int {
        if (completedDayKeys.isEmpty()) return 0
        val today = todayDayKey(nowMillis)
        val yesterdayMillis = previousDayMillis(nowMillis)
        val yesterday = todayDayKey(yesterdayMillis)
        var cursorMillis = when {
            today in completedDayKeys -> nowMillis
            yesterday in completedDayKeys -> yesterdayMillis
            else -> return 0
        }
        var streak = 0
        while (todayDayKey(cursorMillis) in completedDayKeys) {
            streak++
            cursorMillis = previousDayMillis(cursorMillis)
        }
        return streak
    }
}
