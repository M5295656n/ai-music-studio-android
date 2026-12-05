package com.aimusicstudio.data.local

import kotlinx.coroutines.flow.Flow

/**
 * Persistence boundary for generation snapshots. The Room repository is the
 * production implementation; the interface also allows deterministic runtime tests.
 */
interface GenerationTaskStore {
    fun observeTasks(): Flow<List<GenerationTaskEntity>>
    suspend fun save(task: GenerationTaskEntity)
    suspend fun find(taskId: String): GenerationTaskEntity?
    suspend fun recoverAfterProcessRestart(): Int
}
