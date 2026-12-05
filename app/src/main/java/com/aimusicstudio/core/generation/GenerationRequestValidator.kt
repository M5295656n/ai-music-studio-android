package com.aimusicstudio.core.generation

object GenerationRequestValidator {
    fun validate(request: GenerationRequest): List<String> = buildList {
        if (request.prompt.isBlank() && request.lyrics.isNullOrBlank()) {
            add("Добавь описание музыки или текст песни.")
        }
        if (request.durationSeconds !in 10..600) {
            add("Длительность должна быть от 10 до 600 секунд.")
        }
        request.tempoBpm?.let {
            if (it !in 30..300) add("Темп должен быть от 30 до 300 BPM.")
        }
        if (request.mode == GenerationMode.INSTRUMENTAL &&
            request.vocalStyle != VocalStyle.NONE
        ) {
            add("Для инструментальной композиции вокал должен быть отключён.")
        }
        if (request.mode == GenerationMode.SONG &&
            request.vocalStyle == VocalStyle.NONE
        ) {
            add("Для песни выбери мужской или женский вокал.")
        }
    }
}
