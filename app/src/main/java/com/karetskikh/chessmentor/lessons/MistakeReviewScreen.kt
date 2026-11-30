package com.karetskikh.chessmentor.lessons

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun MistakeReviewScreen() {
    val context=LocalContext.current
    val progress=remember(context){LessonProgress(context)}
    var revision by remember{mutableIntStateOf(0)}
    val mistakes=remember(revision){progress.allErrors()}
    Text("Ошибки из тренировок дебютов",color=Color.White,style=MaterialTheme.typography.titleMedium)
    Text("Здесь сохраняются неверные допустимые ходы. После повторения можно убрать ошибку из списка.",color=Color.LightGray)
    if(mistakes.isEmpty()) {
        Text("Пока нет записанных ошибок. Пройди тренировку дебюта.",color=Color.White)
    }
    mistakes.forEach { mistake ->
        val lesson=OpeningLessons.byId(mistake.lessonId)
        val explanation=lesson?.steps?.getOrNull(mistake.stepIndex)?.explanation.orEmpty()
        var showAnswer by remember(mistake){mutableStateOf(false)}
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF22222B))) {
            Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Text(lesson?.title ?: mistake.lessonId,color=Color.White)
                Text("Ход ${mistake.stepIndex+1}: ты выбрал ${mistake.attemptedUci}, по варианту ${mistake.expectedUci}",color=Color.White)
                if(showAnswer) {
                    Text("Правильный ход: ${mistake.expectedUci}",color=Color.White)
                    Text(explanation,color=Color.LightGray)
                }
                OutlinedButton(onClick={showAnswer=!showAnswer}) {
                    Text(if(showAnswer)"Скрыть ответ" else "Показать объяснение")
                }
                OutlinedButton(onClick={progress.clearError(mistake);revision++}) { Text("Повторил, убрать ошибку") }
            }
        }
    }
}
