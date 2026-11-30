package com.karetskikh.chessmentor.lessons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karetskikh.chessmentor.core.BoardPosition
import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove

private val pieces=mapOf('K' to "♔",'Q' to "♕",'R' to "♖",'B' to "♗",'N' to "♘",'P' to "♙",
    'k' to "♚",'q' to "♛",'r' to "♜",'b' to "♝",'n' to "♞",'p' to "♟")

private fun decode(uci:String)=ChessMove(uci.substring(0,2),uci.substring(2,4),uci.getOrNull(4))

@Composable
private fun TrainingBoard(position:BoardPosition, selectable:Boolean, onMove:(ChessMove)->Unit) {
    var selected by remember(position.toFen()) { mutableStateOf<String?>(null) }
    val legal=remember(position.toFen()) { ChessGame(position).legalMoves() }
    val destinations=legal.filter{it.from==selected}.map{it.to}.toSet()
    Column(Modifier.fillMaxWidth()) {
        for(row in 0..7) Row(Modifier.fillMaxWidth()) {
            for(file in 0..7) {
                val sq=""+('a'+file)+(8-row)
                val piece=position.squares[row*8+file]
                val background=when {
                    selected==sq -> Color(0xFFE7B44B)
                    sq in destinations -> Color(0xFF6BAF7C)
                    (row+file)%2==0 -> Color(0xFFF0D9B5)
                    else -> Color(0xFFB58863)
                }
                Box(Modifier.weight(1f).aspectRatio(1f).background(background).clickable(enabled=selectable) {
                    if(piece!=null && piece.isUpperCase()==(position.activeColor=='w')) selected=sq
                    else if(selected!=null) {
                        val options=legal.filter{it.from==selected && it.to==sq}
                        if(options.isNotEmpty())onMove(options.first())
                        selected=null
                    }
                },contentAlignment=Alignment.Center) {
                    if(piece!=null) Text(
                        pieces[piece] ?: "",fontSize=32.sp,
                        color=if(piece.isUpperCase())Color.White else Color(0xFF191919),
                        style=TextStyle(shadow=Shadow(
                            color=if(piece.isUpperCase())Color.Black else Color.White,
                            offset=Offset(0.7f,0.7f),blurRadius=2f
                        ))
                    )
                    if(file==0) Text(
                        (8-row).toString(),fontSize=10.sp,
                        color=if((row+file)%2==0)Color(0xFF8B5B37) else Color(0xFFFFE8C8),
                        modifier=Modifier.align(Alignment.TopStart).padding(start=3.dp,top=1.dp)
                    )
                    if(row==7) Text(
                        ('a'+file).toString(),fontSize=10.sp,
                        color=if((row+file)%2==0)Color(0xFF8B5B37) else Color(0xFFFFE8C8),
                        modifier=Modifier.align(Alignment.BottomEnd).padding(end=3.dp,bottom=1.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OpeningLessonScreen(counterMode:Boolean=false) {
    val context=LocalContext.current
    val progress=remember(context){LessonProgress(context)}
    val speech=remember(context){LessonSpeech(context)}
    DisposableEffect(speech){onDispose{speech.close()}}
    var chosen by remember { mutableStateOf<OpeningLesson?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var practice by remember { mutableStateOf(false) }
    var mistakes by remember { mutableIntStateOf(0) }
    var hintLevel by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var variation by remember { mutableStateOf<ChessGame?>(null) }
    var variationPosition by remember { mutableStateOf<BoardPosition?>(null) }
    if(chosen==null) {
        Text(if(counterMode)"Выбери дебют соперника и потренируй ответы чёрными." else "Выбери дебют. Каждый ход сопровождается объяснением.",color=Color.White)
        Text("Пройдено: ${progress.completedCount()} из ${OpeningLessons.all.size}",color=Color.LightGray)
        for(lesson in OpeningLessons.all) {
            OutlinedButton(onClick={chosen=lesson;index=0;practice=counterMode;mistakes=0;hintLevel=0;feedback="";variation=null;variationPosition=null},modifier=Modifier.fillMaxWidth()) {
                Text(lesson.title+(if(progress.completed(lesson.id))" ✓" else ""))
            }
        }
    } else {
        val lesson=chosen!!
        val game=remember(lesson.id,index) { ChessGame().also { g ->
            lesson.steps.take(index).forEach { g.play(decode(it.uci)) }
        } }
        LaunchedEffect(counterMode,practice,index,lesson.id) {
            if(counterMode && practice && variation==null && index<lesson.steps.size && index%2==0) {
                index++
            }
        }
        Text(lesson.title,color=Color.White,style=MaterialTheme.typography.titleLarge)
        Text(lesson.summary,color=Color.LightGray)
        if(index>0 && variationPosition==null) {
            val completed=lesson.steps[index-1]
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF25252D))) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("Зачем был сделан предыдущий ход?",color=Color(0xFFFFC2C9))
                    Text("${completed.uci.substring(0,2)} → ${completed.uci.substring(2,4)}",color=Color.White)
                    Text(completed.explanation,color=Color.White)
                }
            }
        }
        if(variationPosition!=null) {
            Text("Свободная партия: другой допустимый ход. Теперь можно ходить обеими сторонами.",color=Color.White)
            TrainingBoard(variationPosition!!,true) { move ->
                val free=variation
                if(free!=null) {
                    free.play(move)
                    variationPosition=free.position
                }
            }
            OutlinedButton(onClick={variation=null;variationPosition=null;feedback=""}) {
                Text("Вернуться к учебному варианту")
            }
        } else if(index<lesson.steps.size) {
            val step=lesson.steps[index]
            Text("Ход ${index+1} из ${lesson.steps.size}",color=Color.White)
            if(!practice) {
                Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF25252D))) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Зачем делается этот ход?",color=Color(0xFFFFC2C9))
                        Text("${step.uci.substring(0,2)} → ${step.uci.substring(2,4)}",color=Color.White)
                        Text(step.explanation,color=Color.White)
                    }
                }
            }
            TrainingBoard(game.position,!counterMode || index%2==1) { move ->
                if(move==decode(step.uci)) {
                    feedback="Верно! "+step.explanation
                    index++
                    hintLevel=0
                } else {
                    if(practice) {
                        mistakes++
                        progress.recordError(lesson.id,index,move.from+move.to+(move.promotion?.toString()?:""))
                    }
                    val free=ChessGame().also { g ->
                        lesson.steps.take(index).forEach { g.play(decode(it.uci)) }
                        g.play(move)
                    }
                    variation=free
                    variationPosition=free.position
                    feedback="Это легальный ход, но он отличается от учебного варианта. Продолжай свободную партию или вернись к уроку."
                }
            }
            OutlinedButton(onClick={feedback="Почему? "+step.explanation}) { Text("Почему?") }
            if(!practice) {
                Text("Передвинь фигуру на доске или нажми кнопку для показа следующего хода.",color=Color.LightGray)
                Text("Следующий ход: ${step.uci}",color=Color.White)
                OutlinedButton(onClick={if(!speech.speak(step.explanation))feedback="Русский голос пока недоступен. Проверь настройки синтеза речи на устройстве."}) { Text("🔊 Прослушать объяснение") }
                Button(onClick={index++;hintLevel=0;feedback="Ход выполнен. "+step.explanation}) { Text("Показать следующий ход") }
            } else {
                Text("Сделай следующий ход на доске. Ошибок: $mistakes",color=Color.White)
                OutlinedButton(onClick={hintLevel=(hintLevel+1).coerceAtMost(3)}) { Text("Следующая подсказка") }
                if(hintLevel>=1) Text("Подумай, какую идею преследует ход.",color=Color.LightGray)
                if(hintLevel>=2) Text("Обрати внимание на фигуру на поле ${step.uci.substring(0,2)}.",color=Color.White)
                if(hintLevel>=3) Text("Правильный ход: ${step.uci}. ${step.explanation}",color=Color.White)
                OutlinedButton(onClick={if(!speech.speak(step.explanation))feedback="Русский голос пока недоступен. Проверь настройки синтеза речи на устройстве."}) { Text("🔊 Озвучить подсказку") }
                OutlinedButton(onClick={hintLevel=3}) { Text("Показать ответ") }
            }
        } else {
            LaunchedEffect(lesson.id,practice,index) {
                if(practice) progress.record(lesson.id,mistakes)
            }
            TrainingBoard(game.position,false) {}
            Text("Вариант пройден. Ошибок: $mistakes",color=Color.White)
            if(practice) Text("Лучший результат: ${progress.bestMistakes(lesson.id) ?: mistakes} ошибок",color=Color.LightGray)
            Button(onClick={index=0;practice=true;mistakes=0;hintLevel=0;feedback="";variation=null;variationPosition=null}) { Text("Тренировать ходы") }
        }
        if(feedback.isNotBlank())Text(feedback,color=Color.White)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={if(variation!=null){variation=null;variationPosition=null}else if(index>0)index--;feedback=""},enabled=index>0 || variation!=null) { Text("Назад") }
            OutlinedButton(onClick={chosen=null;index=0;feedback="";variation=null;variationPosition=null}) { Text("К списку") }
        }
    }
}
