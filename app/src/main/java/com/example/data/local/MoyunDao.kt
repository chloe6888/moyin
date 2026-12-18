package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MoyunDao {
    // Practice Records
    @Query("SELECT * FROM practice_records ORDER BY timestampMillis DESC LIMIT 60")
    fun observeRecentRecords(): Flow<List<PracticeRecordEntity>>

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
}
