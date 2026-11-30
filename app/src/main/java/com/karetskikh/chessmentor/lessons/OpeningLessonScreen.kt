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
        Text(lesson.title,color=Color.White,style=MaterialTheme.typography.titleMedium)
        Text(if(practice)"Тренировка: найди правильный ход" else "Обучение: смотри ход и его смысл",color=Color.LightGray,fontSize=13.sp)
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
            Text("Ход ${index+1} / ${lesson.steps.size}  •  ${if(game.position.activeColor=='w')"Белые" else "Чёрные"}",color=Color.White)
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
            if(!practice) {
                Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF25252D))) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Ход: ${step.uci.substring(0,2)} → ${step.uci.substring(2,4)}",color=Color(0xFFFFC2C9))
                        Text(step.explanation,color=Color.White)
                    }
                }
                Button(onClick={index++;hintLevel=0;feedback=""},modifier=Modifier.fillMaxWidth()) {
                    Text("Следующий ход →")
                }
                TextButton(onClick={if(!speech.speak(step.explanation))feedback="Озвучивание недоступно на устройстве."}) {
                    Text("🔊 Слушать объяснение")
                }
            } else {
                Text("Сделай ход на доске. Ошибок: $mistakes",color=Color.LightGray)
                OutlinedButton(onClick={hintLevel=(hintLevel+1).coerceAtMost(3)},modifier=Modifier.fillMaxWidth()) {
                    Text(if(hintLevel>=2)"Показать ответ" else "Подсказка")
                }
                if(hintLevel==1)Text("Подумай, какая фигура поможет выполнить задачу.",color=Color.LightGray)
                if(hintLevel==2)Text("Начни с поля ${step.uci.substring(0,2)}.",color=Color.White)
                if(hintLevel>=3)Text("Ход: ${step.uci.substring(0,2)} → ${step.uci.substring(2,4)}. ${step.explanation}",color=Color.White)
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
        if(feedback.isNotBlank())Text(feedback,color=Color.White,fontSize=13.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={if(variation!=null){variation=null;variationPosition=null}else if(index>0)index--;feedback=""},enabled=index>0 || variation!=null) { Text("← Ход назад") }
            OutlinedButton(onClick={chosen=null;index=0;feedback="";variation=null;variationPosition=null}) { Text("Все дебюты") }
        }
    }
}
