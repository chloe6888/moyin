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
        DailyChallengeLogEntity::class
    ],
    version = 4,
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

        fun getInstance(context: Context): MoyunDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MoyunDatabase::class.java,
                    "moyun_zhengyin.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
