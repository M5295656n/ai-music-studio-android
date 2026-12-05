package com.aimusicstudio.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProjectEntity::class,
        AudioTrackEntity::class,
        GenerationHistoryEntity::class,
        GenerationTaskEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `generation_tasks` (
                        `id` TEXT NOT NULL,
                        `prompt` TEXT NOT NULL,
                        `lyrics` TEXT NOT NULL,
                        `genre` TEXT NOT NULL,
                        `mood` TEXT NOT NULL,
                        `tempoBpm` INTEGER NOT NULL,
                        `instrumental` INTEGER NOT NULL,
                        `vocalStyle` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `progressPercent` INTEGER NOT NULL,
                        `outputFilePath` TEXT,
                        `outputMimeType` TEXT,
                        `durationMillis` INTEGER,
                        `errorMessage` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: StudioDatabase? = null

        fun getInstance(context: Context): StudioDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "ai_music_studio.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
