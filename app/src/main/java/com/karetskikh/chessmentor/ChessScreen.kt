package com.karetskikh.chessmentor

import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.karetskikh.chessmentor.engine.AndroidStockfish
import com.karetskikh.chessmentor.engine.UciProtocol
import androidx.compose.ui.platform.LocalContext
import com.karetskikh.chessmentor.core.PgnExporter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove
import com.karetskikh.chessmentor.data.LocalGameStore

private val glyphs=mapOf('K' to "♔",'Q' to "♕",'R' to "♖",'B' to "♗",'N' to "♘",'P' to "♙",
'k' to "♚",'q' to "♛",'r' to "♜",'b' to "♝",'n' to "♞",'p' to "♟")

@Composable
fun ChessBoardGame() {
    val context=LocalContext.current
    val store=remember(context) { LocalGameStore(context) }
    val game=remember(store) { store.restore() }
    var version by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<Pair<String,String>?>(null) }
    var finished by remember { mutableStateOf(false) }
    var flipped by remember { mutableStateOf(false) }
    var explainMoves by remember { mutableStateOf(false) }
    var moveExplanation by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf(UciProtocol.Difficulty.BEGINNER) }
    var vsComputer by remember { mutableStateOf(false) }
    var humanSide by remember { mutableStateOf('w') }
    var thinking by remember { mutableStateOf(false) }
    var engineMessage by remember { mutableStateOf("") }
    var requestId by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) { onDispose { requestId++ } }
    var message by remember { mutableStateOf(if(game.uciHistory().isEmpty()) "Белые ходят первыми. Нажми на фигуру, затем на подсвеченную клетку." else "Партия восстановлена. Ход "+if(game.position.activeColor=='w')"белых." else "чёрных.") }
    val position=remember(version){game.position}
    val legal=remember(version){game.legalMoves()}
    val targets=legal.filter{it.from==selected}.map{it.to}.toSet()
    fun move(m:ChessMove){
        try{
            val before=game.position
            val sourceIndex=(8-m.from[1].digitToInt())*8+(m.from[0]-'a')
            val targetIndex=(8-m.to[1].digitToInt())*8+(m.to[0]-'a')
            val movingPiece=before.squares[sourceIndex]
            val targetPiece=before.squares[targetIndex]
            val capture=targetPiece!=null ||
                (movingPiece?.uppercaseChar()=='P' && m.from[0]!=m.to[0])
            val castling=movingPiece?.uppercaseChar()=='K' &&
                kotlin.math.abs(m.from[0]-m.to[0])==2
            val result=game.play(m)
            moveExplanation=if(explainMoves) when {
                result.mate -> "Мат: у соперника нет законного ответа на шах."
                result.stalemate -> "Пат: соперник не под шахом, но не может сделать ход."
                result.check -> "Шах: король соперника находится под атакой."
                m.promotion!=null -> "Пешка превратилась в выбранную фигуру."
                castling -> "Рокировка: король и ладья переместились одним ходом."
                capture -> "Взятие: фигура соперника снята с доски."
                else -> "Ход ${m.from}–${m.to} выполнен по правилам. Стратегическая оценка требует анализа движком."
            } else ""
            requestId++;thinking=false
            store.save(game)
            selected=null;pending=null;version++
            finished=result.mate||result.stalemate||result.drawReason!=null
            val next=if(result.position.activeColor=='w')"белых" else "чёрных"
            message=when {
                result.mate -> "Мат! Победа "+if(result.position.activeColor=='w')"чёрных." else "белых."
                result.stalemate -> "Пат. Ничья."
                result.drawReason!=null -> "Ничья: "+result.drawReason
                result.check -> "Шах! Ход "+next+"."
                else -> "Ход "+next+"."
            }
        }catch(e:IllegalArgumentException){message="Этот ход запрещён правилами."}
    }
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text(if(vsComputer)"Игра против компьютера" else "Игра вдвоём на одном телефоне",color=Color.White)
        if(AndroidStockfish.available(context)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Checkbox(checked=vsComputer,onCheckedChange={
                    vsComputer=it;requestId++;thinking=false;engineMessage=""
                })
                Text("Играть против Stockfish",color=Color.White)
            }
            if(vsComputer) {
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={humanSide='w';flipped=false;requestId++;thinking=false;game.reset();store.clear();version++;finished=false;selected=null;pending=null},modifier=Modifier.weight(1f)) {
                        Text(if(humanSide=='w')"Белыми ✓" else "Белыми")
                    }
                    OutlinedButton(onClick={humanSide='b';flipped=true;requestId++;thinking=false;game.reset();store.clear();version++;finished=false;selected=null;pending=null},modifier=Modifier.weight(1f)) {
                        Text(if(humanSide=='b')"Чёрными ✓" else "Чёрными")
                    }
                }
            }
        }
        if(AndroidStockfish.available(context)) {
            Text("Stockfish доступен. Выбери сложность.",color=Color.LightGray,fontSize=13.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                for(level in UciProtocol.Difficulty.entries) {
                    OutlinedButton(onClick={difficulty=level},modifier=Modifier.weight(1f),contentPadding=PaddingValues(2.dp)) {
                        Text(when(level) {
                            UciProtocol.Difficulty.BEGINNER -> "Новичок"
                            UciProtocol.Difficulty.INTERMEDIATE -> "Средний"
                            UciProtocol.Difficulty.ADVANCED -> "Сильный"
                        }+(if(level==difficulty)" ✓" else ""),fontSize=10.sp)
                    }
                }
            }
            if(!vsComputer) Button(enabled=!thinking&&!finished,onClick={
                val currentRequest=++requestId
                val selectedDifficulty=difficulty
                val snapshot=ChessGame(game.initialPosition).also { copy ->
                    game.uciHistory().forEach { uci ->
                        copy.play(UciProtocol.parseMove(uci)!!)
                    }
                }
                thinking=true
                engineMessage="Stockfish думает..."
                Thread {
                    val result=runCatching {
                        AndroidStockfish.start(context).use { session ->
                            session.initialize()
                            session.configure(selectedDifficulty)
                            session.bestMove(snapshot,selectedDifficulty)
                        }
                    }
                    Handler(Looper.getMainLooper()).post {
                        if(currentRequest==requestId) {
                            thinking=false
                            result.onSuccess { best ->
                                if(best!=null && best in game.legalMoves()) {
                                    move(best)
                                    engineMessage=""
                                } else engineMessage="Движок не вернул допустимый ход."
                            }.onFailure { engineMessage="Ошибка Stockfish: ${it.message}" }
                        }
                    }
                }.start()
            }) { Text(if(thinking)"Компьютер думает..." else "Ход компьютера") }
        } else Text("Stockfish ещё не включён в APK. Пока доступна игра вдвоём.",color=Color.LightGray,fontSize=13.sp)
        LaunchedEffect(vsComputer,humanSide,version,difficulty) {
            if(!vsComputer || !AndroidStockfish.available(context) ||
                finished || game.position.activeColor==humanSide || thinking) return@LaunchedEffect
            val currentRequest=++requestId
            val snapshot=ChessGame(game.initialPosition).also { copy ->
                game.uciHistory().forEach { uci -> copy.play(UciProtocol.parseMove(uci)!!) }
            }
            thinking=true
            engineMessage="Stockfish думает..."
            val selectedDifficulty=difficulty
            Thread {
                val result=runCatching {
                    AndroidStockfish.start(context).use { session ->
                        session.initialize()
                        session.configure(selectedDifficulty)
                        session.bestMove(snapshot,selectedDifficulty)
                    }
                }
                Handler(Looper.getMainLooper()).post {
                    if(currentRequest==requestId && vsComputer) {
                        thinking=false
                        result.onSuccess { best ->
                            if(best!=null && best in game.legalMoves()) {
                                move(best)
                                engineMessage=""
                            } else engineMessage="Движок не вернул допустимый ход."
                        }.onFailure { engineMessage="Ошибка Stockfish: ${it.message}" }
                    }
                }
            }.start()
        }
        if(engineMessage.isNotBlank())Text(engineMessage,color=Color.LightGray,fontSize=12.sp)
        Row(verticalAlignment=Alignment.CenterVertically) {
            Checkbox(checked=explainMoves,onCheckedChange={explainMoves=it;if(!it)moveExplanation=""})
            Text("Пояснения ходов",color=Color.White)
        }
        if(moveExplanation.isNotBlank())Text(moveExplanation,color=Color.LightGray,fontSize=13.sp)
        OutlinedButton(onClick={flipped=!flipped}) { Text("Перевернуть доску") }
        Column(Modifier.fillMaxWidth()) {
            for(row in 0..7) {
                Row(Modifier.fillMaxWidth()) {
                    for(file in 0..7) {
                        val actualRow=if(flipped)7-row else row
                        val actualFile=if(flipped)7-file else file
                        val sq= ""+('a'+actualFile)+(8-actualRow)
                        val piece=position.squares[actualRow*8+actualFile]
                        val bg=when {
                            sq==selected -> Color(0xFFE9B751)
                            sq in targets -> Color(0xFF67BA82)
                            (actualRow+actualFile)%2==0 -> Color(0xFFF0D9B5)
                            else -> Color(0xFFB58863)
                        }
                        val pieceName=when(piece?.uppercaseChar()) {
                            'K' -> "король"
                            'Q' -> "ферзь"
                            'R' -> "ладья"
                            'B' -> "слон"
                            'N' -> "конь"
                            'P' -> "пешка"
                            else -> "пустая клетка"
                        }
                        val squareDescription=if(piece==null) "$sq, $pieceName" else "$sq, "+(if(piece.isUpperCase())"белая " else "чёрная ")+pieceName
                        Box(Modifier.weight(1f).aspectRatio(1f).background(bg).semantics { contentDescription=squareDescription }.clickable(enabled=!finished && !thinking && (!vsComputer || position.activeColor==humanSide)) {
                            if(piece!=null && (piece.isUpperCase()==(position.activeColor=='w')))selected=sq
                            else if(selected!=null){
                                val options=legal.filter{it.from==selected&&it.to==sq}
                                if(options.size>1)pending=selected!! to sq
                                else if(options.isNotEmpty())move(options.first())
                                else {selected=null;message="Выбери подсвеченную клетку."}
                            }
                        },contentAlignment=Alignment.Center) {
                            if(piece!=null) Text(
                                glyphs[piece] ?: "",fontSize=32.sp,
                                color=if(piece.isUpperCase())Color.White else Color(0xFF191919),
                                style=TextStyle(shadow=Shadow(
                                    color=if(piece.isUpperCase())Color.Black else Color.White,
                                    offset=Offset(0.7f,0.7f),blurRadius=2f
                                ))
                            )
                            if(file==0) Text(
                                (8-actualRow).toString(),fontSize=10.sp,
                                color=if((actualRow+actualFile)%2==0)Color(0xFF8B5B37) else Color(0xFFFFE8C8),
                                modifier=Modifier.align(Alignment.TopStart).padding(start=3.dp,top=1.dp)
                            )
                            if(row==7) Text(
                                ('a'+actualFile).toString(),fontSize=10.sp,
                                color=if((actualRow+actualFile)%2==0)Color(0xFF8B5B37) else Color(0xFFFFE8C8),
                                modifier=Modifier.align(Alignment.BottomEnd).padding(end=3.dp,bottom=1.dp)
                            )
                        }
                    }
                }
            }
        }
        Text(message,color=Color.White,fontSize=15.sp)
        if(pending!=null){
            Text("В какую фигуру превратить пешку?",color=Color.White)
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                for(p in "qrbn"){
                    OutlinedButton(onClick={val pair=pending!!;move(ChessMove(pair.first,pair.second,p))},
                        modifier=Modifier.weight(1f),contentPadding=PaddingValues(3.dp)){
                        Text(when(p){'q'->"Ферзь";'r'->"Ладья";'b'->"Слон";else->"Конь"},fontSize=10.sp)
                    }
                }
            }
        }
        if(!finished && game.canClaimDraw()) {
            OutlinedButton(onClick={finished=true;selected=null;message="Ничья заявлена по "+if(game.repetitionCount()>=3)"тройному повторению позиции." else "правилу 50 ходов."}) {
                Text("Заявить ничью")
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Button(onClick={requestId++;thinking=false;engineMessage="";game.reset();store.clear();moveExplanation="";version++;selected=null;pending=null;finished=false;message="Новая партия. Ход белых."},modifier=Modifier.weight(1f)){Text("Новая партия")}
            OutlinedButton(onClick={if(game.undo()){moveExplanation="";store.save(game);requestId++;thinking=false;engineMessage="";version++;selected=null;pending=null;finished=false;message="Ход отменён."}},modifier=Modifier.weight(1f)){Text("← Отменить")}
        }
        OutlinedButton(onClick={
            val intent=Intent(Intent.ACTION_SEND).apply {
                type="text/plain"
                putExtra(Intent.EXTRA_SUBJECT,"Chess Mentor AI: партия")
                putExtra(Intent.EXTRA_TEXT,PgnExporter.export(game))
            }
            context.startActivity(Intent.createChooser(intent,"Поделиться партией PGN"))
        }) { Text("Экспортировать партию (PGN)") }
        Text("История: "+game.sanHistory().mapIndexed { i,m -> if(i%2==0) "${Math.floor(i/2.0).toInt()+1}. $m" else m }.joinToString(" "),fontSize=12.sp,color=Color.White)
        Text("FEN: "+position.toFen(),fontSize=11.sp,color=Color.LightGray)
    }
}
