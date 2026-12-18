package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "practice_records")
data class PracticeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: String,
    val text: String,
    val pinyin: String,
    val categoryName: String,
    val focusPhoneme: String,
    val overallScore: Int,
    val initialScore: Int,
    val finalScore: Int,
    val toneScore: Int,
    val fluencyScore: Int = 82,
    val summaryFeedback: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "mistake_items")
data class MistakeItemEntity(
    @PrimaryKey val itemId: String,
    val text: String,
    val pinyin: String,
    val categoryName: String,
    val focusPhoneme: String,
    val articulationGuideName: String,
    val latestScore: Int,
    val bestScore: Int,
    val practiceCount: Int,
    val latestDiagnosis: String,
    val mastered: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_phrases")
data class CustomPhraseEntity(
    @PrimaryKey val id: String,
    val text: String,
    val pinyin: String,
    val focusTag: String,
    val tip: String,
    val articulationGuideName: String,
    val highlightIndicesCsv: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "墨韵学友",
    val dailyGoal: Int = 5,
    val streakDays: Int = 0,
    val lastPracticeDayKey: String = "",
    val inkJadePoints: Int = 0,
    val equippedTitleId: String = "title_default",
    val equippedSealId: String = "seal_default"
)

@Entity(tableName = "unlocked_rewards")
data class UnlockedRewardEntity(
    @PrimaryKey val rewardId: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_challenge_logs")
data class DailyChallengeLogEntity(
    @PrimaryKey val dayKey: String,
    val stage1ItemId: String,
    val stage2ItemId: String,
    val stage3ItemId: String,
    val stage1Score: Int = -1,
    val stage2Score: Int = -1,
    val stage3Score: Int = -1,
    val completed: Boolean = false,
    val completedAtMillis: Long = 0L
)
