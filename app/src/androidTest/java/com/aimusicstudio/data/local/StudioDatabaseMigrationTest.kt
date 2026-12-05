package com.aimusicstudio.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import java.util.UUID
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudioDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private var helper: SupportSQLiteOpenHelper? = null
    private var databaseName: String? = null

    @After
    fun tearDown() {
        helper?.close()
        databaseName?.let(context::deleteDatabase)
    }

    @Test
    fun migrationFromVersionOneCreatesTasksTableAndPreservesExistingData() {
        databaseName = "studio-migration-${UUID.randomUUID()}.db"
        helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(databaseName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        createVersionOneSchema(db)
                        insertLegacyRows(db)
                    }

                    override fun onUpgrade(
                        db: SupportSQLiteDatabase,
                        oldVersion: Int,
                        newVersion: Int
                    ) = Unit
                })
                .build()
        )

        val db = requireNotNull(helper).writableDatabase
        StudioDatabase.MIGRATION_1_2.migrate(db)

        assertEquals("Старый проект должен сохраниться", 1, countRows(db, "projects"))
        assertEquals("Старый аудиотрек должен сохраниться", 1, countRows(db, "audio_tracks"))
        assertEquals("Старая история должна сохраниться", 1, countRows(db, "generation_history"))
        assertEquals("Новая таблица задач должна быть пустой", 0, countRows(db, "generation_tasks"))

        db.query("SELECT title, tempoBpm FROM projects WHERE id = 'legacy-project'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Сохранённый проект", cursor.getString(0))
            assertEquals(118, cursor.getInt(1))
        }

        db.query("SELECT title, mimeType FROM audio_tracks WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Сохранённая запись", cursor.getString(0))
            assertEquals("audio/wav", cursor.getString(1))
        }

        db.query("SELECT requestSummary, status FROM generation_history WHERE id = 'legacy-history'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Старая генерация", cursor.getString(0))
            assertEquals("FAILED", cursor.getString(1))
        }

        db.execSQL(
            """
            INSERT INTO generation_tasks (
                id, prompt, lyrics, genre, mood, tempoBpm, instrumental, vocalStyle,
                status, progressPercent, outputFilePath, outputMimeType, durationMillis,
                errorMessage, createdAt, updatedAt
            ) VALUES (
                'new-task', 'Описание', '', 'Поп', 'Спокойное', 118, 0, 'FEMALE',
                'QUEUED', 0, NULL, NULL, NULL, NULL, 1000, 1000
            )
            """.trimIndent()
        )
        assertEquals("Новая таблица должна принимать задачи", 1, countRows(db, "generation_tasks"))
    }

    private fun countRows(db: SupportSQLiteDatabase, table: String): Int =
        db.query("SELECT COUNT(*) FROM $table").use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getInt(0)
        }

    private fun createVersionOneSchema(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE projects (
                id TEXT NOT NULL PRIMARY KEY,
                title TEXT NOT NULL,
                mode TEXT NOT NULL,
                vocalStyle TEXT NOT NULL,
                prompt TEXT NOT NULL,
                lyrics TEXT NOT NULL,
                genre TEXT NOT NULL,
                mood TEXT NOT NULL,
                tempoBpm INTEGER NOT NULL,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE audio_tracks (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                filePath TEXT NOT NULL,
                mimeType TEXT NOT NULL,
                durationMillis INTEGER NOT NULL,
                importedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE generation_history (
                id TEXT NOT NULL PRIMARY KEY,
                requestSummary TEXT NOT NULL,
                engineId TEXT,
                status TEXT NOT NULL,
                audioTrackId INTEGER,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL,
                errorMessage TEXT
            )
            """.trimIndent()
        )
    }

    private fun insertLegacyRows(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            INSERT INTO projects (
                id, title, mode, vocalStyle, prompt, lyrics, genre, mood,
                tempoBpm, createdAt, updatedAt
            ) VALUES (
                'legacy-project', 'Сохранённый проект', 'SONG', 'FEMALE',
                'Описание', 'Текст', 'Поп', 'Спокойное', 118, 100, 200
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO audio_tracks (
                id, title, filePath, mimeType, durationMillis, importedAt
            ) VALUES (1, 'Сохранённая запись', '/private/track.wav', 'audio/wav', 2500, 150)
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO generation_history (
                id, requestSummary, engineId, status, audioTrackId,
                createdAt, updatedAt, errorMessage
            ) VALUES (
                'legacy-history', 'Старая генерация', NULL, 'FAILED', NULL, 100, 200, 'Ошибка'
            )
            """.trimIndent()
        )
    }
}
