package com.aimusicstudio.core.generation

import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class GenerationRequestValidatorTest {
    @Test
    fun validSongWithMaleVoiceHasNoErrors() {
        val request = GenerationRequest(
            prompt = "Энергичная поп-песня о путешествии",
            mode = GenerationMode.SONG,
            vocalStyle = VocalStyle.MALE,
            tempoBpm = 120,
            durationSeconds = 210
        )

        assertTrue(GenerationRequestValidator.validate(request).isEmpty())
    }

    @Test
    fun songCanBeGeneratedFromUserLyricsWithoutDescription() {
        val request = GenerationRequest(
            prompt = "",
            mode = GenerationMode.SONG,
            vocalStyle = VocalStyle.FEMALE,
            lyrics = "[Verse]\\nМой собственный текст песни"
        )

        assertTrue(GenerationRequestValidator.validate(request).isEmpty())
    }

    @Test
    fun instrumentalRequestRequiresNoVoice() {
        val request = GenerationRequest(
            prompt = "Спокойная фортепианная музыка",
            mode = GenerationMode.INSTRUMENTAL,
            vocalStyle = VocalStyle.MALE
        )

        assertFalse(GenerationRequestValidator.validate(request).isEmpty())
    }

    @Test
    fun songRequiresMaleOrFemaleVoice() {
        val request = GenerationRequest(
            prompt = "Рок-баллада",
            mode = GenerationMode.SONG,
            vocalStyle = VocalStyle.NONE
        )

        assertTrue(GenerationRequestValidator.validate(request).any {
            it.contains("мужской или женский")
        })
    }

    @Test
    fun tempoAndDurationAreValidated() {
        val request = GenerationRequest(
            prompt = "Джаз",
            mode = GenerationMode.INSTRUMENTAL,
            vocalStyle = VocalStyle.NONE,
            tempoBpm = 301,
            durationSeconds = 900
        )

        val errors = GenerationRequestValidator.validate(request)
        assertTrue(errors.any { it.contains("BPM") })
        assertTrue(errors.any { it.contains("Длительность") })
    }
}
