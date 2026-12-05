package com.aimusicstudio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TextButton
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.aimusicstudio.core.generation.GenerationMode
import com.aimusicstudio.core.generation.VocalStyle
import com.aimusicstudio.data.local.AudioTrackEntity
import com.aimusicstudio.data.local.GenerationTaskEntity
import com.aimusicstudio.data.local.GenerationTaskRepository
import com.aimusicstudio.data.local.ProjectEntity
import com.aimusicstudio.data.local.StudioDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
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

private enum class StudioTab(val title: String) {
    CREATE("Создать"),
    PROJECTS("Проекты"),
    LIBRARY("Библиотека"),
    HISTORY("История")
}

@Composable
private fun StudioHome() {
    val context = LocalContext.current
    val dao = remember { StudioDatabase.getInstance(context).studioDao() }
    val taskRepository = remember(dao) { GenerationTaskRepository(dao) }
    val scope = rememberCoroutineScope()
    val projects by dao.observeProjects().collectAsState(initial = emptyList())
    val tracks by dao.observeAudioTracks().collectAsState(initial = emptyList())
    val history by dao.observeGenerationHistory().collectAsState(initial = emptyList())
    val generationTasks by taskRepository.observeTasks().collectAsState(initial = emptyList())

    var selectedTab by rememberSaveable { mutableStateOf(StudioTab.CREATE.name) }
    var mode by rememberSaveable { mutableStateOf(GenerationMode.SONG.name) }
    var voice by rememberSaveable { mutableStateOf(VocalStyle.FEMALE.name) }
    var prompt by rememberSaveable { mutableStateOf("") }
    var lyrics by rememberSaveable { mutableStateOf("") }
    var genre by rememberSaveable { mutableStateOf("Поп") }
    var mood by rememberSaveable { mutableStateOf("Вдохновляющее") }
    var tempo by rememberSaveable { mutableStateOf(120f) }
    var notice by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(taskRepository) {
        runCatching { taskRepository.recoverAfterProcessRestart() }
            .onFailure { notice = "Не удалось восстановить историю генерации" }
    }
    var playingTrackId by remember { mutableStateOf<Long?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    val player = remember(context) { ExoPlayer.Builder(context).build() }
    val playerListener = remember {
        object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
    }
    DisposableEffect(player) {
        player.addListener(playerListener)
        onDispose {
            player.removeListener(playerListener)
            player.release()
        }
    }

    val importAudio = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching { importAudioFile(context, uri) }
                    .onSuccess { track ->
                        dao.addAudioTrack(track)
                        notice = "Аудиофайл добавлен в библиотеку"
                    }
                    .onFailure { error ->
                        notice = error.message ?: "Не удалось импортировать аудио"
                    }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "AI MUSIC STUDIO",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text("Твоя музыкальная студия", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        TabRow(selectedTabIndex = StudioTab.valueOf(selectedTab).ordinal) {
            StudioTab.values().forEach { tab ->
                Tab(
                    selected = selectedTab == tab.name,
                    onClick = { selectedTab = tab.name },
                    text = { Text(tab.title, fontSize = 12.sp) }
                )
            }
        }

        if (notice.isNotBlank()) {
            Text(
                notice,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                fontSize = 12.sp
            )
        }

        when (StudioTab.valueOf(selectedTab)) {
            StudioTab.CREATE -> CreateProjectScreen(
                mode = mode,
                onModeChange = { mode = it },
                voice = voice,
                onVoiceChange = { voice = it },
                prompt = prompt,
                onPromptChange = { prompt = it },
                lyrics = lyrics,
                onLyricsChange = { lyrics = it },
                genre = genre,
                onGenreChange = { genre = it },
                mood = mood,
                onMoodChange = { mood = it },
                tempo = tempo,
                onTempoChange = { tempo = it },
                onSave = {
                    val now = System.currentTimeMillis()
                    val title = prompt.trim().take(48).ifBlank { "Новый проект — $genre" }
                    scope.launch {
                        dao.saveProject(
                            ProjectEntity(
                                id = UUID.randomUUID().toString(),
                                title = title,
                                mode = mode,
                                vocalStyle = voice,
                                prompt = prompt.trim(),
                                lyrics = lyrics.trim(),
                                genre = genre,
                                mood = mood,
                                tempoBpm = tempo.roundToInt(),
                                createdAt = now,
                                updatedAt = now
                            )
                        )
                        notice = "Проект сохранён на устройстве"
                        selectedTab = StudioTab.PROJECTS.name
                    }
                }
            )
            StudioTab.PROJECTS -> ProjectsScreen(
                projects = projects,
                onOpen = { project ->
                    mode = project.mode
                    voice = project.vocalStyle
                    prompt = project.prompt
                    lyrics = project.lyrics
                    genre = project.genre
                    mood = project.mood
                    tempo = project.tempoBpm.toFloat()
                    selectedTab = StudioTab.CREATE.name
                    notice = "Проект открыт для редактирования"
                },
                onDelete = { project ->
                    scope.launch {
                        dao.deleteProject(project.id)
                        notice = "Проект удалён"
                    }
                }
            )
            StudioTab.LIBRARY -> LibraryScreen(
                tracks = tracks,
                onImport = { importAudio.launch(arrayOf("audio/*")) },
                onPlay = { track ->
                    if (playingTrackId == track.id && isPlaying) {
                        player.pause()
                    } else {
                        playingTrackId = track.id
                        player.setMediaItem(MediaItem.fromUri(Uri.fromFile(File(track.filePath))))
                        player.prepare()
                        player.play()
                    }
                },
                onDelete = { track ->
                    scope.launch {
                        if (playingTrackId == track.id) {
                            player.stop()
                            player.clearMediaItems()
                            playingTrackId = null
                            isPlaying = false
                        }
                        dao.deleteAudioTrack(track.id)
                        withContext(Dispatchers.IO) {
                            File(track.filePath).delete()
                        }
                        notice = "Аудиофайл удалён из библиотеки"
                    }
                },
                playingTrackId = playingTrackId,
                isPlaying = isPlaying
            )
            StudioTab.HISTORY -> HistoryScreen(historyCount = history.size, tasks = generationTasks)
        }
    }
}

@Composable
private fun CreateProjectScreen(
    mode: String,
    onModeChange: (String) -> Unit,
    voice: String,
    onVoiceChange: (String) -> Unit,
    prompt: String,
    onPromptChange: (String) -> Unit,
    lyrics: String,
    onLyricsChange: (String) -> Unit,
    genre: String,
    onGenreChange: (String) -> Unit,
    mood: String,
    onMoodChange: (String) -> Unit,
    tempo: Float,
    onTempoChange: (Float) -> Unit,
    onSave: () -> Unit
) {
    val isInstrumental = mode == GenerationMode.INSTRUMENTAL.name
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                            onModeChange(GenerationMode.SONG.name)
                            if (voice == VocalStyle.NONE.name) onVoiceChange(VocalStyle.FEMALE.name)
                        },
                        label = { Text("Песня с вокалом") }
                    )
                    FilterChip(
                        selected = isInstrumental,
                        onClick = {
                            onModeChange(GenerationMode.INSTRUMENTAL.name)
                            onVoiceChange(VocalStyle.NONE.name)
                        },
                        label = { Text("Инструментал") }
                    )
                }

                if (!isInstrumental) {
                    Text("ТИП ВОКАЛА", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = voice == VocalStyle.FEMALE.name,
                            onClick = { onVoiceChange(VocalStyle.FEMALE.name) },
                            label = { Text("Женский") }
                        )
                        FilterChip(
                            selected = voice == VocalStyle.MALE.name,
                            onClick = { onVoiceChange(VocalStyle.MALE.name) },
                            label = { Text("Мужской") }
                        )
                    }
                }

                Text("ОПИСАНИЕ МУЗЫКИ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                OutlinedTextField(
                    value = prompt,
                    onValueChange = onPromptChange,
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
                        onValueChange = onLyricsChange,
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
                    onSelect = onGenreChange
                )

                Text("НАСТРОЕНИЕ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                ChoiceChips(
                    values = listOf("Вдохновляющее", "Романтичное", "Грустное", "Энергичное", "Спокойное"),
                    selected = mood,
                    onSelect = onMoodChange
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ТЕМП")
                    Text("${tempo.roundToInt()} BPM", color = MaterialTheme.colorScheme.primary)
                }
                Slider(value = tempo, onValueChange = onTempoChange, valueRange = 60f..180f)

                Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                    Text("Сохранить проект")
                }
                Text(
                    "Проект сохраняется локально. Создание аудио станет доступно после подключения настоящего движка.",
                    color = Color(0xFFB8B1C8),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun ProjectsScreen(
    projects: List<ProjectEntity>,
    onOpen: (ProjectEntity) -> Unit,
    onDelete: (ProjectEntity) -> Unit
) {
    var projectToDelete by remember { mutableStateOf<ProjectEntity?>(null) }
    if (projects.isEmpty()) {
        EmptyState(
            title = "Пока нет проектов",
            description = "Настрой композицию на вкладке «Создать» и нажми «Сохранить проект»."
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(projects, key = { it.id }) { project ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF242132))
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(project.title, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${project.genre} • ${project.mood} • ${project.tempoBpm} BPM",
                            color = Color(0xFFB8B1C8),
                            fontSize = 12.sp
                        )
                        Text(
                            if (project.mode == GenerationMode.INSTRUMENTAL.name) "Инструментал" else "Песня • ${if (project.vocalStyle == VocalStyle.MALE.name) "мужской" else "женский"} вокал",
                            color = Color(0xFF92929E),
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onOpen(project) }) {
                                Text("Открыть")
                            }
                            TextButton(onClick = { projectToDelete = project }) {
                                Text("Удалить", color = Color(0xFFFF8A80))
                            }
                        }
                    }
                }
            }
        }
    }
    projectToDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { projectToDelete = null },
            title = { Text("Удалить проект?") },
            text = { Text("Проект «${project.title}» будет удалён с устройства.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(project)
                    projectToDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { projectToDelete = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun LibraryScreen(
    tracks: List<AudioTrackEntity>,
    onImport: () -> Unit,
    onPlay: (AudioTrackEntity) -> Unit,
    onDelete: (AudioTrackEntity) -> Unit,
    playingTrackId: Long?,
    isPlaying: Boolean
) {
    var trackToDelete by remember { mutableStateOf<AudioTrackEntity?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onImport, modifier = Modifier.fillMaxWidth()) {
            Text("Импортировать аудиофайл")
        }
        Text(
            "Поддерживаются аудиофайлы, выбранные на устройстве. В библиотеке отображаются только реально сохранённые файлы.",
            color = Color(0xFF92929E),
            fontSize = 12.sp
        )
        if (tracks.isEmpty()) {
            EmptyState(
                title = "Библиотека пуста",
                description = "Импортируй свой аудиофайл. Сгенерированные треки появятся здесь после подключения реального движка."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tracks, key = { it.id }) { track ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF242132))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, fontWeight = FontWeight.SemiBold)
                                Text(formatDuration(track.durationMillis), color = Color(0xFF92929E), fontSize = 12.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(onClick = { onPlay(track) }) {
                                    Text(if (playingTrackId == track.id && isPlaying) "Пауза" else "Играть")
                                }
                                TextButton(onClick = { trackToDelete = track }) {
                                    Text("Удалить", color = Color(0xFFFF8A80))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    trackToDelete?.let { track ->
        AlertDialog(
            onDismissRequest = { trackToDelete = null },
            title = { Text("Удалить аудиофайл?") },
            text = { Text("«${track.title}» будет удалён из библиотеки и из памяти приложения.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(track)
                    trackToDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { trackToDelete = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun HistoryScreen(historyCount: Int, tasks: List<GenerationTaskEntity>) {
    if (tasks.isEmpty()) {
        EmptyState(
            title = if (historyCount == 0) "История пока пуста" else "Записи истории: $historyCount",
            description = "Здесь будут отображаться сохранённые задания генерации. Новые демонстрационные записи не создаются."
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(tasks, key = { it.id }) { task ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF242132))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(task.prompt, fontWeight = FontWeight.SemiBold)
                    Text(task.genre + " • " + task.mood + " • " + task.tempoBpm + " BPM", color = Color(0xFFB8B1C8), fontSize = 12.sp)
                    Text(if (task.instrumental) "Инструментал" else "Песня • " + task.vocalStyle + " вокал", color = Color(0xFF92929E), fontSize = 12.sp)
                    Text(generationTaskStatusLabel(task.status), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                    if (task.progressPercent > 0) Text("Последний прогресс: " + task.progressPercent + "%", color = Color(0xFFB8B1C8), fontSize = 12.sp)
                    task.errorMessage?.takeIf { it.isNotBlank() }?.let { Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp) }
                    task.outputFilePath?.let { path ->
                        Text(if (File(path).isFile) "Аудиофайл сохранён" else "Файл результата не найден", color = Color(0xFF92929E), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun generationTaskStatusLabel(status: String): String = when (status) {
    "QUEUED" -> "В очереди"
    "PREPARING" -> "Подготовка"
    "RUNNING" -> "Выполняется"
    "SUCCEEDED", "COMPLETED" -> "Готово"
    "FAILED" -> "Ошибка"
    "CANCELLED" -> "Отменено"
    "INTERRUPTED" -> "Прервано: приложение было закрыто"
    else -> "Статус: " + status
}

@Composable
private fun EmptyState(title: String, description: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color(0xFF92929E), fontSize = 13.sp)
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

private suspend fun importAudioFile(context: Context, uri: Uri): AudioTrackEntity =
    withContext(Dispatchers.IO) {
        val mimeType = context.contentResolver.getType(uri)
            ?: throw IllegalArgumentException("Не удалось определить формат аудио")
        require(mimeType.startsWith("audio/")) { "Выбранный файл не является аудио" }

        val displayName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
        } ?: "Аудиозапись"

        val extension = when (mimeType.lowercase()) {
            "audio/mpeg", "audio/mp3" -> "mp3"
            "audio/wav", "audio/x-wav" -> "wav"
            "audio/mp4", "audio/x-m4a" -> "m4a"
            "audio/flac" -> "flac"
            "audio/ogg", "application/ogg" -> "ogg"
            "audio/aac" -> "aac"
            else -> "audio"
        }

        val directory = File(context.filesDir, "audio").apply { mkdirs() }
        val destination = File(directory, "${UUID.randomUUID()}.$extension")
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalArgumentException("Не удалось открыть выбранный файл")
            input.use { source -> destination.outputStream().use { target -> source.copyTo(target) } }
            require(destination.exists() && destination.length() > 0L) { "Аудиофайл пуст или не был сохранён" }

            val duration = runCatching {
                MediaMetadataRetriever().let { retriever ->
                    try {
                        retriever.setDataSource(destination.absolutePath)
                        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                    } finally {
                        retriever.release()
                    }
                }
            }.getOrDefault(0L)

            AudioTrackEntity(
                title = displayName,
                filePath = destination.absolutePath,
                mimeType = mimeType,
                durationMillis = duration,
                importedAt = System.currentTimeMillis()
            )
        } catch (error: Exception) {
            destination.delete()
            throw error
        }
    }

private fun formatDuration(durationMillis: Long): String {
    if (durationMillis <= 0L) return "Длительность не определена"
    val totalSeconds = durationMillis / 1000
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}
