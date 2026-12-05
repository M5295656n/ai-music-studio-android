package com.aimusicstudio.generation.runtime

import java.io.File
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Validated input for a single music-generation attempt.
 * The engine implementation is supplied separately (local or remote backend).
 */
data class GenerationRequest(
    val prompt: String,
    val lyrics: String = "",
    val genre: String,
    val mood: String,
    val tempoBpm: Int,
    val instrumental: Boolean,
    val vocalStyle: String
) {
    fun validationError(): String? = when {
        prompt.isBlank() -> "Добавь описание будущей композиции"
        prompt.length > 2_000 -> "Описание слишком длинное (максимум 2000 символов)"
        lyrics.length > 10_000 -> "Текст песни слишком длинный (максимум 10000 символов)"
        genre.isBlank() -> "Выбери жанр"
        mood.isBlank() -> "Выбери настроение"
        tempoBpm !in 40..240 -> "Темп должен быть от 40 до 240 BPM"
        instrumental && vocalStyle != "NONE" -> "Для инструментальной композиции вокал должен быть отключён"
        !instrumental && vocalStyle !in setOf("MALE", "FEMALE") -> "Выбери мужской или женский вокал"
        else -> null
    }
}

data class GeneratedAudio(
    val file: File,
    val mimeType: String,
    val durationMs: Long? = null
)

/** A real generation engine must return a real, readable audio file. */
interface MusicGenerationEngine {
    suspend fun generate(
        request: GenerationRequest,
        onProgress: (Int) -> Unit
    ): GeneratedAudio
}

sealed interface GenerationStatus {
    data object Idle : GenerationStatus
    data class Queued(val id: String) : GenerationStatus
    data class Running(val id: String, val progressPercent: Int) : GenerationStatus
    data class Succeeded(val id: String, val audio: GeneratedAudio) : GenerationStatus
    data class Failed(val id: String, val message: String) : GenerationStatus
    data class Cancelled(val id: String) : GenerationStatus
}

/**
 * Coordinates one generation at a time. It never marks a task successful
 * until the engine's output exists, is non-empty, readable and audio-typed.
 */
class GenerationCoordinator(
    private val engine: MusicGenerationEngine,
    private val scope: CoroutineScope
) {
    private val lock = Any()
    private val mutableStatus = MutableStateFlow<GenerationStatus>(GenerationStatus.Idle)
    val status: StateFlow<GenerationStatus> = mutableStatus.asStateFlow()

    private var activeJob: Job? = null

    fun start(request: GenerationRequest, taskId: String = UUID.randomUUID().toString()): String {
        request.validationError()?.let { throw IllegalArgumentException(it) }

        synchronized(lock) {
            check(activeJob?.isActive != true) { "Генерация уже выполняется" }
            require(taskId.isNotBlank()) { "Идентификатор задачи не может быть пустым" }
            val id = taskId
            mutableStatus.value = GenerationStatus.Queued(id)
            activeJob = scope.launch {
                mutableStatus.value = GenerationStatus.Running(id, 0)
                try {
                    val audio = engine.generate(request) { rawProgress ->
                        synchronized(lock) {
                            val current = mutableStatus.value
                            if (current is GenerationStatus.Running && current.id == id) {
                                val progress = rawProgress.coerceIn(0, 100)
                                mutableStatus.value = current.copy(
                                    progressPercent = maxOf(current.progressPercent, progress)
                                )
                            }
                        }
                    }
                    validateGeneratedAudio(audio)
                    synchronized(lock) {
                        val current = mutableStatus.value
                        if (current is GenerationStatus.Running && current.id == id) {
                            mutableStatus.value = GenerationStatus.Succeeded(id, audio)
                            activeJob = null
                        }
                    }
                } catch (cancelled: CancellationException) {
                    synchronized(lock) {
                        val current = mutableStatus.value
                        val currentId = when (current) {
                            is GenerationStatus.Running -> current.id
                            is GenerationStatus.Queued -> current.id
                            else -> null
                        }
                        if (currentId == id) {
                            mutableStatus.value = GenerationStatus.Cancelled(id)
                        }
                        if (activeJob?.isActive != true) activeJob = null
                    }
                    throw cancelled
                } catch (error: Throwable) {
                    synchronized(lock) {
                        val current = mutableStatus.value
                        if (current is GenerationStatus.Running && current.id == id) {
                            mutableStatus.value = GenerationStatus.Failed(
                                id,
                                error.message?.takeIf { it.isNotBlank() } ?: "Не удалось создать аудио"
                            )
                            activeJob = null
                        }
                    }
                }
            }
            return id
        }
    }

    fun cancel(): Boolean = synchronized(lock) {
        val current = mutableStatus.value
        val id = when (current) {
            is GenerationStatus.Queued -> current.id
            is GenerationStatus.Running -> current.id
            else -> return@synchronized false
        }
        activeJob?.cancel()
        activeJob = null
        mutableStatus.value = GenerationStatus.Cancelled(id)
        true
    }

    fun reset() = synchronized(lock) {
        check(activeJob?.isActive != true) { "Нельзя сбросить активную генерацию" }
        mutableStatus.value = GenerationStatus.Idle
        activeJob = null
    }

    private fun validateGeneratedAudio(audio: GeneratedAudio) {
        require(audio.mimeType.startsWith("audio/")) { "Движок вернул файл неподдерживаемого типа" }
        require(audio.file.isFile && audio.file.length() > 0L && audio.file.canRead()) {
            "Движок не создал доступный аудиофайл"
        }
        audio.file.inputStream().use { input ->
            require(input.read() >= 0) { "Созданный аудиофайл пуст" }
        }
        require(audio.durationMs == null || audio.durationMs > 0L) {
            "Движок вернул некорректную длительность аудио"
        }
    }
}
