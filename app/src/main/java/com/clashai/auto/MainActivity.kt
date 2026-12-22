package com.clashai.auto

import android.os.Bundle
import android.content.Intent
import android.media.projection.MediaProjectionManager
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Bg = Color(0xFF0B1018)
private val Surface = Color(0xFF171F2B)
private val Accent = Color(0xFF77E0C3)

class MainActivity : ComponentActivity() {
    private val captureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val service = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, result.data)
            }
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(service) else startService(service)
            Toast.makeText(this, "Разрешение получено. ClashAI делает один снимок экрана.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Захват экрана отменён.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestScreenCapture() {
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        captureLauncher.launch(manager.createScreenCaptureIntent())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClashAiApp(onCapture = { requestScreenCapture() }) }
    }
}

@Composable
private fun ClashAiApp(onCapture: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Surface, primary = Accent,
        secondary = Color(0xFF8AB4F8)
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Surface) {
                    val labels = listOf("Главная", "Анализ", "План", "Профиль")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Analytics, Icons.Default.Build, Icons.Default.Person)
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = page == index,
                            onClick = { page = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                0 -> HomePage(Modifier.padding(padding), onAnalyze = { page = 1 }, onPlan = { page = 2 })
                1 -> AnalysisPage(Modifier.padding(padding), onCapture)
                2 -> PlanPage(Modifier.padding(padding))
                else -> ProfilePage(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Page(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}

@Composable
private fun HomePage(modifier: Modifier, onAnalyze: () -> Unit, onPlan: () -> Unit) {
    Page("ClashAI 2.0", modifier) {
        Text("Умный компаньон для развития твоей деревни", color = Color.LightGray)
        Panel {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Accent)
                Text("Центр управления", color = Accent, fontWeight = FontWeight.Bold)
            }
            Text("Анализируй базу, планируй улучшения и отслеживай развитие в одном месте.")
            Button(onClick = onAnalyze, modifier = Modifier.fillMaxWidth()) { Text("Открыть анализ деревни") }
            OutlinedButton(onClick = onPlan, modifier = Modifier.fillMaxWidth()) { Text("Мой план прокачки") }
        }
        Panel {
            Text("Модули компаньона", fontWeight = FontWeight.Bold)
            FeatureLine("Аналитика ресурсов", "Золото, эликсир и тёмный эликсир")
            FeatureLine("Планировщик", "Приоритеты и очередь улучшений")
            FeatureLine("История", "Отслеживание изменений профиля")
            FeatureLine("Экранный анализ", "Следующий этап — захват экрана с разрешения Android")
        }
        Panel {
            Text("Статус разработки", color = Accent, fontWeight = FontWeight.Bold)
            Text("Версия 2.0 — расширенный интерфейс и планирование.")
            Text("ClashAI не нажимает кнопки и не выполняет игровые действия вместо игрока.", color = Color.LightGray)
        }
    }
}

@Composable
private fun FeatureLine(title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("• $title", fontWeight = FontWeight.SemiBold)
        Text(detail, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AnalysisPage(modifier: Modifier, onCapture: () -> Unit) {
    var townHall by remember { mutableStateOf("10") }
    var gold by remember { mutableStateOf("") }
    var elixir by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf("") }
    var builders by remember { mutableStateOf("5") }
    var notes by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    Page("Анализ деревни", modifier) {
        Panel {
            Text("Параметры базы", color = Accent, fontWeight = FontWeight.Bold)
            NumberField("Уровень ратуши", townHall) { townHall = it; saved = false }
            NumberField("Золото", gold) { gold = it; saved = false }
            NumberField("Эликсир", elixir) { elixir = it; saved = false }
            NumberField("Тёмный эликсир", dark) { dark = it; saved = false }
            NumberField("Свободные строители", builders) { builders = it; saved = false }
            OutlinedTextField(notes, { notes = it; saved = false }, label = { Text("Заметки о деревне") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Button(onClick = { saved = true }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить данные на экране") }
            if (saved) Text("Данные приняты. Используй их для составления плана.", color = Accent)
        }
        Panel {
            Text("Экранный анализ", fontWeight = FontWeight.Bold)
            Text("Можно сделать один снимок экрана после системного разрешения Android. Снимок сохранится внутри ClashAI; скрытая запись не ведётся.", color = Color.LightGray)\n            Button(onClick = onCapture, modifier = Modifier.fillMaxWidth()) { Text("Разрешить и сделать снимок экрана") }\n            Text("Файл: latest_screen_capture.png (внутреннее хранилище приложения).", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.filter(Char::isDigit)) },
        label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true
    )
}

@Composable
private fun PlanPage(modifier: Modifier) {
    var priorities by remember { mutableStateOf(listOf("Лаборатория и войска", "Ключевые оборонительные здания", "Хранилища и добывающие здания")) }
    var custom by remember { mutableStateOf("") }
    Page("План прокачки", modifier) {
        Panel {
            Text("Рекомендуемая очередь", color = Accent, fontWeight = FontWeight.Bold)
            priorities.forEachIndexed { index, item ->
                Text("${index + 1}. $item")
            }
            Text("Порядок ориентировочный: сверяй стоимость, доступность и длительность в игре.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
        }
        Panel {
            Text("Добавить цель", fontWeight = FontWeight.Bold)
            OutlinedTextField(custom, { custom = it }, label = { Text("Например: улучшить лабораторию") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { if (custom.isNotBlank()) { priorities = priorities + custom.trim(); custom = "" } }, modifier = Modifier.fillMaxWidth()) { Text("Добавить в план") }
            OutlinedButton(onClick = { if (priorities.isNotEmpty()) priorities = priorities.dropLast(1) }, modifier = Modifier.fillMaxWidth()) { Text("Удалить последнюю цель") }
        }
        Panel {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Accent)
                Text("Напоминания", fontWeight = FontWeight.Bold)
            }
            Text("Раздел подготовлен для будущих таймеров и уведомлений. Автоматические действия в игре не выполняются.", color = Color.LightGray)
        }
    }
}

@Composable
private fun ProfilePage(modifier: Modifier) {
    Page("Профиль деревни", modifier) {
        Panel {
            Text("ClashAI Companion", color = Accent, fontWeight = FontWeight.Bold)
            Text("Версия приложения: 2.0")
            Text("Устройство: Android")
            Text("Режим: анализ и планирование")
        }
        Panel {
            Text("Следующие возможности", fontWeight = FontWeight.Bold)
            FeatureLine("Сохранение профиля", "Постоянное хранение параметров деревни")
            FeatureLine("Захват экрана", "Только после системного разрешения")
            FeatureLine("Распознавание", "Определение ресурсов и элементов интерфейса")
            FeatureLine("Таймеры", "Напоминания о запланированных целях")
        }
    }
}
