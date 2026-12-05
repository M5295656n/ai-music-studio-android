package com.aimusicstudio.core.generation

import kotlinx.coroutines.flow.Flow

/**
 * Provider boundary for real music-generation engines.
 *
 * Implementations must report completion only after a real audio artifact
 * has been created and verified. Network/cloud providers and on-device
 * providers can be added without coupling them to the UI.
 */
interface MusicGenerationEngine {
    val engineId: String

    suspend fun start(request: GenerationRequest): GenerationJob

    fun observe(jobId: String): Flow<GenerationStatus>

    suspend fun cancel(jobId: String)
}
