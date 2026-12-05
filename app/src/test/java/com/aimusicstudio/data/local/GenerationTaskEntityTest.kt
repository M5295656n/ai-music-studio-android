package com.aimusicstudio.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GenerationTaskEntityTest {
    @Test
    fun newTaskSnapshotKeepsRequestAndQueuedState() {
        val task = GenerationTaskEntity(
            id = "task-1",
            prompt = "Поп-баллада с пианино",
            lyrics = "Мой текст",
            genre = "Поп",
            mood = "Романтичное",
            tempoBpm = 112,
            instrumental = false,
            vocalStyle = "FEMALE",
            status = "QUEUED",
            progressPercent = 0,
            createdAt = 100L,
            updatedAt = 100L
        )

        assertEquals("task-1", task.id)
        assertEquals("Поп-баллада с пианино", task.prompt)
        assertEquals("Мой текст", task.lyrics)
        assertEquals("QUEUED", task.status)
        assertEquals(0, task.progressPercent)
        assertNull(task.outputFilePath)
    }

    @Test
    fun interruptedTaskCanRetainLastKnownProgressWithoutFakeOutput() {
        val task = GenerationTaskEntity(
            id = "task-2",
            prompt = "Инструментальная музыка",
            lyrics = "",
            genre = "Электроника",
            mood = "Спокойное",
            tempoBpm = 100,
            instrumental = true,
            vocalStyle = "NONE",
            status = "INTERRUPTED",
            progressPercent = 35,
            errorMessage = "Приложение было закрыто",
            createdAt = 100L,
            updatedAt = 200L
        )

        assertEquals("INTERRUPTED", task.status)
        assertEquals(35, task.progressPercent)
        assertNull(task.outputFilePath)
        assertNull(task.outputMimeType)
    }
}
