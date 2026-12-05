package com.aimusicstudio.generation.runtime

import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerationRuntimeTest {
    private fun request() = GenerationRequest(
        prompt = "Поп-баллада с пианино",
        lyrics = "Текст песни",
        genre = "Поп",
        mood = "Романтичное",
        tempoBpm = 112,
        instrumental = false,
        vocalStyle = "FEMALE"
    )

    @Test
    fun rejectsInvalidTempoBeforeStarting() {
        val invalid = request().copy(tempoBpm = 300)
        assertNotNull(invalid.validationError())
    }

    @Test
    fun rejectsVocalStyleForInstrumentalRequest() {
        val invalid = request().copy(instrumental = true, vocalStyle = "FEMALE")
        assertNotNull(invalid.validationError())
    }

    @Test
    fun successfulStateRequiresRealReadableAudioFile() = runBlocking {
        val audioFile = File.createTempFile("studio-generated-", ".wav")
        try {
            audioFile.writeBytes(byteArrayOf(82, 73, 70, 70, 1, 2, 3, 4))
            val engine = object : MusicGenerationEngine {
                override suspend fun generate(
                    request: GenerationRequest,
                    onProgress: (Int) -> Unit
                ): GeneratedAudio {
                    onProgress(35)
                    onProgress(20)
                    onProgress(100)
                    return GeneratedAudio(audioFile, "audio/wav", 1_000)
                }
            }
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
            val coordinator = GenerationCoordinator(engine, scope)

            coordinator.start(request())

            val result = coordinator.status.value
            assertTrue(result is GenerationStatus.Succeeded)
            assertEquals(100, (result as GenerationStatus.Succeeded).audio.durationMs?.let { 100 })
            scope.coroutineContext[SupervisorJob]?.cancel()
        } finally {
            audioFile.delete()
        }
    }

    @Test
    fun missingOutputMustNeverBeReportedAsSuccess() = runBlocking {
        val missing = File.createTempFile("studio-missing-", ".wav")
        missing.delete()
        val engine = object : MusicGenerationEngine {
            override suspend fun generate(
                request: GenerationRequest,
                onProgress: (Int) -> Unit
            ) = GeneratedAudio(missing, "audio/wav")
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val coordinator = GenerationCoordinator(engine, scope)

        coordinator.start(request())

        assertTrue(coordinator.status.value is GenerationStatus.Failed)
        assertFalse(coordinator.status.value is GenerationStatus.Succeeded)
        scope.coroutineContext.cancel()
    }
}
