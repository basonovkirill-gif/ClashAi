package com.clashai.auto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Bg = Color(0xFF0D1117)
private val Surface = Color(0xFF161B22)
private val Accent = Color(0xFF76D7C4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClashAiApp() }
    }
}

@Composable
private fun ClashAiApp() {
    var page by remember { mutableStateOf(0) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = Surface,
            primary = Accent,
            secondary = Color(0xFF8AB4F8)
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Surface) {
                    NavigationBarItem(selected = page == 0, onClick = { page = 0 },
                        icon = { Icon(Icons.Default.Home, null) }, label = { Text("Главная") })
                    NavigationBarItem(selected = page == 1, onClick = { page = 1 },
                        icon = { Icon(Icons.Default.Analytics, null) }, label = { Text("Анализ") })
                    NavigationBarItem(selected = page == 2, onClick = { page = 2 },
                        icon = { Icon(Icons.Default.Build, null) }, label = { Text("План") })
                    NavigationBarItem(selected = page == 3, onClick = { page = 3 },
                        icon = { Icon(Icons.Default.Person, null) }, label = { Text("Профиль") })
                }
            }
        ) { padding ->
            when (page) {
                0 -> HomePage(Modifier.padding(padding))
                1 -> AnalysisPage(Modifier.padding(padding))
                2 -> PlanPage(Modifier.padding(padding))
                else -> ProfilePage(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun PageColumn(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun HomePage(modifier: Modifier = Modifier) {
    PageColumn("ClashAI", modifier) {
        Text("Твой помощник по развитию деревни", color = Color.LightGray)
        Panel {
            Text("Статус проекта", color = Accent, fontWeight = FontWeight.SemiBold)
            Text("Прототип интерфейса готовится к расширению.")
            Text("Пока данные вводятся вручную; распознавание экрана ещё не подключено.", color = Color.LightGray)
        }
        Panel {
            Text("Быстрый старт", fontWeight = FontWeight.SemiBold)
            Text("1. Укажи уровень ратуши в разделе «Анализ».")
            Text("2. Запиши ресурсы и важные наблюдения.")
            Text("3. Составь список улучшений в разделе «План».")
        }
        Panel {
            Text("Важно", color = Accent, fontWeight = FontWeight.SemiBold)
            Text("ClashAI не управляет игрой и не нажимает кнопки. Все действия в Clash of Clans выполняешь ты сам.")
        }
    }
}

@Composable
private fun AnalysisPage(modifier: Modifier = Modifier) {
    var townHall by remember { mutableStateOf("10") }
    var gold by remember { mutableStateOf("") }
    var elixir by remember { mutableStateOf("") }
    var darkElixir by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    PageColumn("Анализ деревни", modifier) {
        Panel {
            OutlinedTextField(townHall, { townHall = it }, label = { Text("Уровень ратуши") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(gold, { gold = it }, label = { Text("Золото") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(elixir, { elixir = it }, label = { Text("Эликсир") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(darkElixir, { darkElixir = it }, label = { Text("Тёмный эликсир") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(notes, { notes = it }, label = { Text("Заметки") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        Text("Поля пока работают как локальная форма текущего экрана. Сохранение будет добавлено позже.", color = Color.LightGray)
    }
}

@Composable
private fun PlanPage(modifier: Modifier = Modifier) {
    PageColumn("План улучшений", modifier) {
        Panel {
            Text("Рекомендуемый порядок", color = Accent, fontWeight = FontWeight.SemiBold)
            Text("• Сначала оцени доступные ресурсы и свободных строителей.")
            Text("• Сравни стоимость и длительность улучшений.")
            Text("• Не забывай про лабораторию и улучшение войск.")
            Text("• Оставь запас ресурсов на ближайшие цели.")
        }
        Panel {
            Text("Подсказка")
            Text("Это общие рекомендации, а не автоматическое управление игрой. Проверяй актуальные цены и время в самой игре.")
        }
    }
}

@Composable
private fun ProfilePage(modifier: Modifier = Modifier) {
    PageColumn("Профиль", modifier) {
        Panel {
            Text("ClashAI Auto", fontWeight = FontWeight.Bold)
            Text("Версия 0.1.0")
            Text("Устройство: Android")
            Text("Режим: ручной анализ и планирование")
        }
    }
}
