package com.aimusicstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aimusicstudio.core.generation.GenerationMode
import com.aimusicstudio.core.generation.VocalStyle
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFB69CFF),
                    secondary = Color(0xFF80CBC4),
                    background = Color(0xFF101014),
                    surface = Color(0xFF1B1B22)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StudioHome()
                }
            }
        }
    }
}

@Composable
private fun StudioHome() {
    var mode by rememberSaveable { mutableStateOf(GenerationMode.SONG.name) }
    var voice by rememberSaveable { mutableStateOf(VocalStyle.FEMALE.name) }
    var prompt by rememberSaveable { mutableStateOf("") }
    var lyrics by rememberSaveable { mutableStateOf("") }
    var genre by rememberSaveable { mutableStateOf("Поп") }
    var mood by rememberSaveable { mutableStateOf("Вдохновляющее") }
    var tempo by rememberSaveable { mutableStateOf(120f) }

    val isInstrumental = mode == GenerationMode.INSTRUMENTAL.name

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "AI MUSIC STUDIO",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text("Новый музыкальный проект", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(
                "Настрой звучание будущей композиции",
                color = Color(0xFFB7B7C2)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF242132))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ФОРМАТ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isInstrumental,
                        onClick = {
                            mode = GenerationMode.SONG.name
                            if (voice == VocalStyle.NONE.name) voice = VocalStyle.FEMALE.name
                        },
                        label = { Text("Песня с вокалом") }
                    )
                    FilterChip(
                        selected = isInstrumental,
                        onClick = {
                            mode = GenerationMode.INSTRUMENTAL.name
                            voice = VocalStyle.NONE.name
                        },
                        label = { Text("Инструментал") }
                    )
                }

                if (!isInstrumental) {
                    Text("ТИП ВОКАЛА", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = voice == VocalStyle.FEMALE.name,
                            onClick = { voice = VocalStyle.FEMALE.name },
                            label = { Text("Женский") }
                        )
                        FilterChip(
                            selected = voice == VocalStyle.MALE.name,
                            onClick = { voice = VocalStyle.MALE.name },
                            label = { Text("Мужской") }
                        )
                    }
                }

                Text("ОПИСАНИЕ МУЗЫКИ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    placeholder = {
                        Text("Например: атмосферная поп-баллада с мягким пианино и мощным припевом")
                    },
                    supportingText = { Text("Опиши жанр, инструменты, настроение и звучание") }
                )

                if (!isInstrumental) {
                    Text("СВОЙ ТЕКСТ ПЕСНИ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = lyrics,
                        onValueChange = { lyrics = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        placeholder = { Text("[Куплет]\nВведи слова своей песни...") },
                        supportingText = { Text("Можно оставить пустым и создать текст по описанию") }
                    )
                }

                Text("ЖАНР", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                ChoiceChips(
                    values = listOf("Поп", "Рок", "Хип-хоп", "Электроника", "Джаз", "Классика"),
                    selected = genre,
                    onSelect = { genre = it }
                )

                Text("НАСТРОЕНИЕ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                ChoiceChips(
                    values = listOf("Вдохновляющее", "Романтичное", "Грустное", "Энергичное", "Спокойное"),
                    selected = mood,
                    onSelect = { mood = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ТЕМП")
                    Text("${tempo.roundToInt()} BPM", color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = tempo,
                    onValueChange = { tempo = it },
                    valueRange = 60f..180f
                )

                Button(
                    onClick = { },
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Создать композицию")
                }
                Text(
                    "Форма уже готова. Генерация станет доступна после подключения и проверки настоящего движка.",
                    color = Color(0xFFB8B1C8),
                    fontSize = 12.sp
                )
            }
        }

        Text("БИБЛИОТЕКА И ИСТОРИЯ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        Text(
            "Следующий этап — сохранение проектов, список готовых композиций и история генераций.",
            color = Color(0xFF92929E),
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ChoiceChips(
    values: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        values.chunked(3).forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                line.forEach { value ->
                    FilterChip(
                        selected = selected == value,
                        onClick = { onSelect(value) },
                        label = { Text(value) }
                    )
                }
            }
        }
    }
}
