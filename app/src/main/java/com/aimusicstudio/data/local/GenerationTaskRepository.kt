package com.aimusicstudio.data.local

import kotlinx.coroutines.flow.Flow

/**
 * Room-backed storage for durable generation task snapshots.
 *
 * Recovery deliberately marks unfinished tasks as INTERRUPTED. Resuming the
 * actual model execution is only safe once an engine supports durable job IDs.
 */
class GenerationTaskRepository(
    private val dao: StudioDao
) : GenerationTaskStore {
    override fun observeTasks(): Flow<List<GenerationTaskEntity>> =
        dao.observeGenerationTasks()

    override suspend fun save(task: GenerationTaskEntity) {
        require(task.id.isNotBlank()) { "Идентификатор задачи не может быть пустым" }
        require(task.tempoBpm in 40..240) { "Некорректный темп задачи" }
        require(task.progressPercent in 0..100) { "Прогресс должен быть от 0 до 100" }
        dao.saveGenerationTask(task.copy(updatedAt = System.currentTimeMillis()))
    }

    override suspend fun find(taskId: String): GenerationTaskEntity? =
        dao.getGenerationTask(taskId)

    override suspend fun recoverAfterProcessRestart(): Int =
        dao.markInterruptedGenerationTasks(
            updatedAt = System.currentTimeMillis(),
            errorMessage = "Приложение было закрыто до завершения генерации"
        )
}
