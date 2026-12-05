package com.aimusicstudio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val mode: String,
    val vocalStyle: String,
    val prompt: String,
    val lyrics: String,
    val genre: String,
    val mood: String,
    val tempoBpm: Int,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "audio_tracks")
data class AudioTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val filePath: String,
    val mimeType: String,
    val durationMillis: Long,
    val importedAt: Long
)

@Entity(tableName = "generation_history")
data class GenerationHistoryEntity(
    @PrimaryKey val id: String,
    val requestSummary: String,
    val engineId: String?,
    val status: String,
    val audioTrackId: Long?,
    val createdAt: Long,
    val updatedAt: Long,
    val errorMessage: String? = null
)
