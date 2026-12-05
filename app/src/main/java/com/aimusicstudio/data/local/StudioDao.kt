package com.aimusicstudio.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProject(project: ProjectEntity)

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)

    @Insert
    suspend fun addAudioTrack(track: AudioTrackEntity): Long

    @Query("SELECT * FROM audio_tracks ORDER BY importedAt DESC")
    fun observeAudioTracks(): Flow<List<AudioTrackEntity>>

    @Query("DELETE FROM audio_tracks WHERE id = :trackId")
    suspend fun deleteAudioTrack(trackId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGenerationHistory(item: GenerationHistoryEntity)

    @Query("SELECT * FROM generation_history ORDER BY updatedAt DESC")
    fun observeGenerationHistory(): Flow<List<GenerationHistoryEntity>>
}
