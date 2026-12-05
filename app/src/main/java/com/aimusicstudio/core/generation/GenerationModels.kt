package com.aimusicstudio.core.generation

enum class GenerationMode {
    SONG,
    INSTRUMENTAL
}

enum class VocalStyle {
    MALE,
    FEMALE,
    NONE
}

data class GenerationRequest(
    val prompt: String,
    val mode: GenerationMode,
    val vocalStyle: VocalStyle,
    val lyrics: String? = null,
    val genre: String? = null,
    val mood: String? = null,
    val tempoBpm: Int? = null,
    val durationSeconds: Int = 180
)

data class GenerationJob(
    val id: String,
    val engineId: String
)

data class AudioArtifact(
    val filePath: String,
    val mimeType: String,
    val durationMillis: Long,
    val sampleRateHz: Int,
    val channels: Int
)

sealed interface GenerationStatus {
    data object Queued : GenerationStatus
    data object Preparing : GenerationStatus
    data class Generating(val progressPercent: Int?) : GenerationStatus
    data class Completed(val artifact: AudioArtifact) : GenerationStatus
    data class Failed(val code: String, val message: String) : GenerationStatus
    data object Cancelled : GenerationStatus
}
