package com.karetskikh.chessmentor.lessons

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove

@Composable
fun OpeningLessonScreen() {
    var chosen by remember { mutableStateOf<OpeningLesson?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var practice by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    if(chosen==null) {
        Text("Выбери дебют. В каждом варианте объясняется каждый ход.",color=Color.White)
        for(lesson in OpeningLessons.all){
            OutlinedButton(onClick={chosen=lesson;index=0;practice=false;feedback=""},modifier=Modifier.fillMaxWidth()){
                Text(lesson.title)
            }
        }
    } else {
        val lesson=chosen!!
        val game=remember(lesson.id,index) { ChessGame().also { g->
            lesson.steps.take(index).forEach { step ->
                val u=step.uci
                g.play(ChessMove(u.substring(0,2),u.substring(2,4),u.getOrNull(4)))
            }
        } }
        Text(lesson.title,color=Color.White,style=MaterialTheme.typography.titleLarge)
        Text(lesson.summary,color=Color.LightGray)
        Text("Шаг ${index+1} из ${lesson.steps.size}",color=Color.LightGray)
        if(index<lesson.steps.size){
            val step=lesson.steps[index]
            Text("Ход: ${step.uci}",color=Color.White)
            Text(if(practice)"Попробуй вспомнить ход и сравни с подсказкой." else step.explanation,color=Color.White)
            if(practice){
                OutlinedButton(onClick={feedback=step.explanation}){Text("Показать объяснение")}
                if(feedback.isNotBlank())Text(feedback,color=Color.White)
            }
            Button(onClick={index++;feedback=""}){Text("Следующий ход")}
        } else {
            Text("Вариант изучен! Можно повторить его в режиме тренировки.",color=Color.White)
            Button(onClick={index=0;practice=true;feedback=""}){Text("Повторить")}
        }
        Text("Позиция: ${game.position.toFen()}",color=Color.LightGray)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            OutlinedButton(onClick={if(index>0)index--;feedback=""},enabled=index>0){Text("Назад")}
            OutlinedButton(onClick={chosen=null;index=0;feedback=""}){Text("К списку")}
        }
    }
}
