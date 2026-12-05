package com.aimusicstudio.generation.runtime

import com.aimusicstudio.data.local.GenerationTaskEntity
import com.aimusicstudio.data.local.GenerationTaskRepository
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Persists a task before handing it to the engine coordinator, then mirrors
 * every state/progress update into Room. Recovery remains the repository's
 * responsibility; this class does not pretend an interrupted model job resumed.
 */
class PersistentGenerationCoordinator(
    private val coordinator: GenerationCoordinator,
    private val repository: GenerationTaskRepository,
    private val scope: CoroutineScope
) {
    private val startMutex = Mutex()

    val status = coordinator.status

    suspend fun start(request: GenerationRequest): String = startMutex.withLock {
        request.validationError()?.let { throw IllegalArgumentException(it) }
        val current = coordinator.status.value
        check(current !is GenerationStatus.Queued && current !is GenerationStatus.Running) {
            "Генерация уже выполняется"
        }

        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val snapshot = GenerationTaskEntity(
            id = id,
            prompt = request.prompt,
            lyrics = request.lyrics,
            genre = request.genre,
            mood = request.mood,
            tempoBpm = request.tempoBpm,
            instrumental = request.instrumental,
            vocalStyle = request.vocalStyle,
            status = "QUEUED",
            progressPercent = 0,
            createdAt = now,
            updatedAt = now
        )

        // Save first, so even an immediate process death leaves a recoverable task.
        repository.save(snapshot)
        try {
            coordinator.start(request, id)
        } catch (error: Throwable) {
            repository.save(
                snapshot.copy(
                    status = "FAILED",
                    errorMessage = error.message?.takeIf { it.isNotBlank() }
                        ?: "Не удалось запустить генерацию"
                )
            )
            throw error
        }

        scope.launch {
            coordinator.status
                .filter { it.taskIdOrNull() == id }
                .onEach { state -> repository.save(snapshot.withStatus(state)) }
                .takeWhile { !it.isTerminal() }
                .collect()
        }
        id
    }

    fun cancel(): Boolean = coordinator.cancel()

    fun reset() = coordinator.reset()

    private fun GenerationStatus.taskIdOrNull(): String? = when (this) {
        is GenerationStatus.Queued -> id
        is GenerationStatus.Running -> id
        is GenerationStatus.Succeeded -> id
        is GenerationStatus.Failed -> id
        is GenerationStatus.Cancelled -> id
        GenerationStatus.Idle -> null
    }

    private fun GenerationStatus.isTerminal(): Boolean =
        this is GenerationStatus.Succeeded ||
            this is GenerationStatus.Failed ||
            this is GenerationStatus.Cancelled

    private fun GenerationTaskEntity.withStatus(state: GenerationStatus): GenerationTaskEntity =
        when (state) {
            is GenerationStatus.Queued -> copy(status = "QUEUED", progressPercent = 0)
            is GenerationStatus.Running -> copy(
                status = "RUNNING",
                progressPercent = state.progressPercent.coerceIn(0, 100)
            )
            is GenerationStatus.Succeeded -> copy(
                status = "SUCCEEDED",
                progressPercent = 100,
                outputFilePath = state.audio.file.absolutePath,
                outputMimeType = state.audio.mimeType,
                durationMillis = state.audio.durationMs,
                errorMessage = null
            )
            is GenerationStatus.Failed -> copy(
                status = "FAILED",
                errorMessage = state.message
            )
            is GenerationStatus.Cancelled -> copy(status = "CANCELLED")
            GenerationStatus.Idle -> this
        }
}
