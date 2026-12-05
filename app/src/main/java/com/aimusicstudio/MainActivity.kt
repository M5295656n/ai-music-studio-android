package com.aimusicstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colors = darkColorScheme(
                primary = Color(0xFFB69CFF),
                secondary = Color(0xFF80CBC4),
                background = Color(0xFF101014),
                surface = Color(0xFF1B1B22)
            )
            MaterialTheme(colorScheme = colors) {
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "AI MUSIC STUDIO",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "Твоя музыкальная студия",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Создавай песни и инструментальную музыку",
                color = Color(0xFFB7B7C2)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF242132))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("НОВЫЙ ПРОЕКТ", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Text("Какую музыку создадим?", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Опиши звучание, настроение и идею будущей композиции.",
                    color = Color(0xFFC5C2D0)
                )
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false
                ) {
                    Text("Создать композицию")
                }
                Text(
                    "Генератор будет подключён после проверки бесплатных моделей.",
                    color = Color(0xFFAAA5B8),
                    fontSize = 12.sp
                )
            }
        }

        Text("ТВОЯ СТУДИЯ", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StudioTile("🎤", "Песни", "Вокал и текст", Modifier.weight(1f))
            StudioTile("🎹", "Инструментал", "Музыка без вокала", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StudioTile("📚", "Библиотека", "Твои проекты", Modifier.weight(1f))
            StudioTile("🎚️", "Настройки", "Жанр и звучание", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Стартовая версия интерфейса. Генерация пока не подключена.",
            color = Color(0xFF858590),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun StudioTile(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1B22))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(emoji, fontSize = 24.sp)
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color(0xFF9D9DA8), fontSize = 11.sp)
        }
    }
}
