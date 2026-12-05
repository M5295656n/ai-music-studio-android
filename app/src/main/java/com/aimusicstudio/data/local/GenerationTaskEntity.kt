package com.aimusicstudio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Durable snapshot of a generation request and its last known state.
 * Running tasks are marked INTERRUPTED after process restart until a resumable
 * engine backend is available; they are never silently reported as completed.
 */
@Entity(tableName = "generation_tasks")
data class GenerationTaskEntity(
    @PrimaryKey val id: String,
    val prompt: String,
    val lyrics: String,
    val genre: String,
    val mood: String,
    val tempoBpm: Int,
    val instrumental: Boolean,
    val vocalStyle: String,
    val status: String,
    val progressPercent: Int,
    val outputFilePath: String? = null,
    val outputMimeType: String? = null,
    val durationMillis: Long? = null,
    val errorMessage: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
