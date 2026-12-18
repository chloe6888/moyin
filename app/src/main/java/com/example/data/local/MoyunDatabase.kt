package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PracticeRecordEntity::class,
        MistakeItemEntity::class,
        CustomPhraseEntity::class,
        UserProfileEntity::class,
        DailyChallengeLogEntity::class,
        UnlockedRewardEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MoyunDatabase : RoomDatabase() {
    abstract fun moyunDao(): MoyunDao

    companion object {
        @Volatile
        private var INSTANCE: MoyunDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE practice_records ADD COLUMN fluencyScore INTEGER NOT NULL DEFAULT 82"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_challenge_logs` (
                        `dayKey` TEXT NOT NULL,
                        `stage1ItemId` TEXT NOT NULL,
                        `stage2ItemId` TEXT NOT NULL,
                        `stage3ItemId` TEXT NOT NULL,
                        `stage1Score` INTEGER NOT NULL,
                        `stage2Score` INTEGER NOT NULL,
                        `stage3Score` INTEGER NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `completedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`dayKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        internal val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE custom_phrases ADD COLUMN highlightIndicesCsv TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN inkJadePoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN equippedTitleId TEXT NOT NULL DEFAULT 'title_default'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN equippedSealId TEXT NOT NULL DEFAULT 'seal_default'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `unlocked_rewards` (
                        `rewardId` TEXT NOT NULL,
                        `unlockedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`rewardId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): MoyunDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MoyunDatabase::class.java,
                    "moyun_zhengyin.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
