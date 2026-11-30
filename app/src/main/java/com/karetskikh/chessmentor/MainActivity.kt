package com.karetskikh.chessmentor

import android.os.Bundle
import com.karetskikh.chessmentor.lessons.OpeningLessonScreen
import com.karetskikh.chessmentor.lessons.MistakeReviewScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val black = Color(0xFF101014)
private val red = Color(0xFFD52D44)
private val panel = Color(0xFF22222B)
private val pieces = listOf(
    "♜♞♝♛♚♝♞♜", "♟♟♟♟♟♟♟♟", "        ", "        ",
    "        ", "        ", "♙♙♙♙♙♙♙♙", "♖♘♗♕♔♗♘♖"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChessMentorApp() }
    }
}

@Composable
private fun ChessMentorApp() {
    var page by remember { mutableStateOf("Главная") }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = red, background = black, surface = panel, onBackground = Color.White
    )) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(black),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("CHESS MENTOR AI", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Нативная версия • альфа", color = Color.LightGray, fontSize = 13.sp)
            }
            if (page == "Главная") {
                item {
                    Text("Учимся играть с пониманием", color = Color.White, fontSize = 21.sp)
                    Text("Можно попробовать партию вдвоём. Игра с компьютером пока в разработке, а дебюты уже доступны для изучения.", color = Color.LightGray)
                }
                item { SectionButton("Играть", "Офлайн-партия вдвоём на одном телефоне") { page = "Доска" } }
                item { SectionButton("Изучить дебют", "6 вариантов с объяснениями каждого хода") { page = "Дебюты" } }
                item { SectionButton("Противостоять дебюту", "Тренировка ответов чёрными против дебютных линий") { page = "Противодействие" } }
                item { SectionButton("Мои ошибки", "Разбор ошибок из тренировок") { page = "Ошибки" } }
                item { SectionButton("Настройки", "Темы, звук, уровень: в разработке") { page = "Настройки" } }
            } else {
                item { TextButton(onClick = { page = "Главная" }) { Text("← На главную") } }
                item { Text(page, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                if (page == "Доска") {
                    item { ChessBoardGame() }
                    item { Text("Офлайн-партия для двух игроков. Полная проверка всех правил и ничьих ещё продолжается.", color = Color.LightGray) }
                } else if (page == "Дебюты") {
                    item { OpeningLessonScreen() }
                } else if (page == "Противодействие") {
                    item { OpeningLessonScreen(counterMode=true) }
                } else if (page == "Ошибки") {
                    item { MistakeReviewScreen() }
                } else {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                            Text("Раздел «$page» запланирован в ТЗ v1.0. Пока не реализован. Здесь не будет имитации работающего тренера.", modifier = Modifier.padding(18.dp), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionButton(title: String, detail: String, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
            Spacer(Modifier.height(5.dp))
            Text(detail, color = Color.LightGray, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ChessBoardPreview() {
    Column(Modifier.fillMaxWidth()) {
        for (rank in 0 until 8) {
            Row(Modifier.fillMaxWidth()) {
                for (file in 0 until 8) {
                    val light = (rank + file) % 2 == 0
                    Box(
                        modifier = Modifier.weight(1f).aspectRatio(1f).background(
                            if (light) Color(0xFFE2DDD5) else Color(0xFF89838B)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        val symbol = pieces[rank][file].toString().trim()
                        Text(
                            text = symbol,
                            fontSize = 30.sp,
                            textAlign = TextAlign.Center,
                            color = if (rank >= 6) Color.White else Color.Black
                        )
                    }
                }
            }
        }
    }
}
