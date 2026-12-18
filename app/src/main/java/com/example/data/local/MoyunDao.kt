package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class ItemBestScoreRow(
    val itemId: String,
    val bestScore: Int
)

data class PracticeStatsAggregate(
    val totalCount: Int = 0,
    val avgOverall: Double? = null,
    val avgInitial: Double? = null,
    val avgFinal: Double? = null,
    val avgTone: Double? = null,
    val avgFluency: Double? = null
)

data class CategoryStatsRow(
    val categoryName: String,
    val practiceCount: Int,
    val avgOverall: Double?
)

@Dao
interface MoyunDao {
    // Practice Records
    @Query("SELECT * FROM practice_records ORDER BY timestampMillis DESC LIMIT 60")
    fun observeRecentRecords(): Flow<List<PracticeRecordEntity>>

    @Query("SELECT timestampMillis FROM practice_records WHERE timestampMillis >= :sinceMillis")
    fun observePracticeTimestampsSince(sinceMillis: Long): Flow<List<Long>>

    @Query("SELECT itemId, MAX(overallScore) AS bestScore FROM practice_records GROUP BY itemId")
    fun observeBestScoreByItem(): Flow<List<ItemBestScoreRow>>

    @Query(
        """
        SELECT COUNT(*) AS totalCount,
               AVG(overallScore) AS avgOverall,
               AVG(initialScore) AS avgInitial,
               AVG(finalScore) AS avgFinal,
               AVG(toneScore) AS avgTone,
               AVG(fluencyScore) AS avgFluency
        FROM practice_records
        """
    )
    fun observeOverallStats(): Flow<PracticeStatsAggregate>

    @Query(
        """
        SELECT categoryName,
               COUNT(*) AS practiceCount,
               AVG(overallScore) AS avgOverall
        FROM practice_records
        GROUP BY categoryName
        """
    )
    fun observeCategoryStats(): Flow<List<CategoryStatsRow>>

    @Query("SELECT COUNT(*) FROM practice_records WHERE timestampMillis >= :startOfDayMillis")
    fun observeTodayCount(startOfDayMillis: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: PracticeRecordEntity)

    // Mistake Notebook
    @Query("SELECT * FROM mistake_items ORDER BY mastered ASC, updatedAtMillis DESC")
    fun observeMistakes(): Flow<List<MistakeItemEntity>>

    @Query("SELECT * FROM mistake_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getMistakeById(itemId: String): MistakeItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(item: MistakeItemEntity)

    @Query("UPDATE mistake_items SET mastered = :mastered, updatedAtMillis = :updatedAt WHERE itemId = :itemId")
    suspend fun updateMistakeMastered(itemId: String, mastered: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM mistake_items WHERE itemId = :itemId")
    suspend fun deleteMistake(itemId: String)

    // Custom Phrases
    @Query("SELECT * FROM custom_phrases ORDER BY createdAtMillis DESC")
    fun observeCustomPhrases(): Flow<List<CustomPhraseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomPhrase(phrase: CustomPhraseEntity)

    @Query("DELETE FROM custom_phrases WHERE id = :id")
    suspend fun deleteCustomPhrase(id: String)

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Daily Challenge Gauntlet Logs
    @Query("SELECT * FROM daily_challenge_logs ORDER BY dayKey DESC")
    fun observeAllChallengeLogs(): Flow<List<DailyChallengeLogEntity>>

    @Query("SELECT * FROM daily_challenge_logs WHERE dayKey = :dayKey LIMIT 1")
    suspend fun getChallengeLogOnce(dayKey: String): DailyChallengeLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallengeLog(log: DailyChallengeLogEntity)

    // Unlocked Virtual Rewards
    @Query("SELECT * FROM unlocked_rewards ORDER BY unlockedAtMillis DESC")
    fun observeUnlockedRewards(): Flow<List<UnlockedRewardEntity>>

    @Query("SELECT * FROM unlocked_rewards WHERE rewardId = :rewardId LIMIT 1")
    suspend fun getUnlockedRewardOnce(rewardId: String): UnlockedRewardEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedReward(reward: UnlockedRewardEntity)
}
