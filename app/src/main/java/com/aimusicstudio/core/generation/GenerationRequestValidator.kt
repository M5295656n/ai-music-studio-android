package com.aimusicstudio.core.generation

object GenerationRequestValidator {
    fun validate(request: GenerationRequest): List<String> = buildList {
        if (request.prompt.isBlank()) add("Опиши будущую композицию.")
        if (request.durationSeconds !in 10..600) {
            add("Длительность должна быть от 10 до 600 секунд.")
        }
        request.tempoBpm?.let {
            if (it !in 40..240) add("Темп должен быть от 40 до 240 BPM.")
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
