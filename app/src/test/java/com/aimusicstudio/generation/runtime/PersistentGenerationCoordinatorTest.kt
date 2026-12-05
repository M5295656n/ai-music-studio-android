package com.aimusicstudio.generation.runtime

import com.aimusicstudio.data.local.GenerationTaskEntity
import com.aimusicstudio.data.local.GenerationTaskStore
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistentGenerationCoordinatorTest {
    private fun request() = GenerationRequest(
        prompt = "Поп-баллада с пианино",
        lyrics = "Текст песни",
        genre = "Поп",
        mood = "Романтичное",
        tempoBpm = 112,
        instrumental = false,
        vocalStyle = "FEMALE"
    )

    private class InMemoryTaskStore : GenerationTaskStore {
        val tasks = linkedMapOf<String, GenerationTaskEntity>()

        override fun observeTasks(): Flow<List<GenerationTaskEntity>> =
            flowOf(tasks.values.toList())

        override suspend fun save(task: GenerationTaskEntity) {
            tasks[task.id] = task
        }

        override suspend fun find(taskId: String): GenerationTaskEntity? = tasks[taskId]

        override suspend fun recoverAfterProcessRestart(): Int = 0
    }

    private fun scope() = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @Test
    fun queuedSnapshotIsSavedBeforeEngineStartsAndSuccessStoresRealAudio() = runBlocking {
        val store = InMemoryTaskStore()
        val audio = File.createTempFile("persistent-generation-", ".wav")
        val appScope = scope()
        try {
            audio.writeBytes(byteArrayOf(82, 73, 70, 70, 1, 2, 3, 4))
            val engine = object : MusicGenerationEngine {
                override suspend fun generate(
                    request: GenerationRequest,
                    onProgress: (Int) -> Unit
                ): GeneratedAudio {
                    val queued = store.tasks.values.single()
                    assertEquals("QUEUED", queued.status)
                    assertEquals(0, queued.progressPercent)
                    onProgress(60)
                    return GeneratedAudio(audio, "audio/wav", 2_500)
                }
            }
            val runtime = PersistentGenerationCoordinator(
                GenerationCoordinator(engine, appScope),
                store,
                appScope
            )

            val id = runtime.start(request())
            val saved = store.find(id)

            assertNotNull(saved)
            assertEquals("SUCCEEDED", saved?.status)
            assertEquals(100, saved?.progressPercent)
            assertEquals(audio.absolutePath, saved?.outputFilePath)
            assertEquals("audio/wav", saved?.outputMimeType)
            assertEquals(2_500L, saved?.durationMillis)
            assertEquals("Поп-баллада с пианино", saved?.prompt)
        } finally {
            appScope.cancel()
            audio.delete()
        }
    }

    @Test
    fun runningProgressIsPersistedAndCannotMoveBackwards() = runBlocking {
        val store = InMemoryTaskStore()
        val continueEngine = CompletableDeferred<Unit>()
        val appScope = scope()
        val audio = File.createTempFile("persistent-progress-", ".wav")
        try {
            audio.writeBytes(byteArrayOf(1, 2, 3, 4))
            val engine = object : MusicGenerationEngine {
                override suspend fun generate(
                    request: GenerationRequest,
                    onProgress: (Int) -> Unit
                ): GeneratedAudio {
                    onProgress(45)
                    onProgress(20)
                    continueEngine.await()
                    return GeneratedAudio(audio, "audio/wav", 1_000)
                }
            }
            val runtime = PersistentGenerationCoordinator(
                GenerationCoordinator(engine, appScope),
                store,
                appScope
            )

            val id = runtime.start(request())
            val running = store.find(id)
            assertEquals("RUNNING", running?.status)
            assertEquals(45, running?.progressPercent)

            continueEngine.complete(Unit)
            assertEquals("SUCCEEDED", store.find(id)?.status)
        } finally {
            appScope.cancel()
            audio.delete()
        }
    }

    @Test
    fun missingAudioIsPersistedAsFailureNotSuccess() = runBlocking {
        val store = InMemoryTaskStore()
        val missing = File.createTempFile("persistent-missing-", ".wav")
        missing.delete()
        val appScope = scope()
        try {
            val engine = object : MusicGenerationEngine {
                override suspend fun generate(
                    request: GenerationRequest,
                    onProgress: (Int) -> Unit
                ) = GeneratedAudio(missing, "audio/wav")
            }
            val runtime = PersistentGenerationCoordinator(
                GenerationCoordinator(engine, appScope),
                store,
                appScope
            )

            val id = runtime.start(request())
            val saved = store.find(id)

            assertEquals("FAILED", saved?.status)
            assertNotNull(saved?.errorMessage)
            assertFalse(saved?.status == "SUCCEEDED")
            assertEquals(null, saved?.outputFilePath)
        } finally {
            appScope.cancel()
        }
    }

    @Test
    fun invalidRequestIsRejectedWithoutCreatingTask() = runBlocking {
        val store = InMemoryTaskStore()
        val appScope = scope()
        val engine = object : MusicGenerationEngine {
            override suspend fun generate(
                request: GenerationRequest,
                onProgress: (Int) -> Unit
            ): GeneratedAudio = error("Engine must not be called for invalid input")
        }
        try {
            val runtime = PersistentGenerationCoordinator(
                GenerationCoordinator(engine, appScope),
                store,
                appScope
            )

            val error = runCatching { runtime.start(request().copy(tempoBpm = 300)) }.exceptionOrNull()

            assertTrue(error is IllegalArgumentException)
            assertTrue(store.tasks.isEmpty())
        } finally {
            appScope.cancel()
        }
    }
}
