package com.karetskikh.chessmentor

import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.karetskikh.chessmentor.core.PgnExporter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove

private val glyphs=mapOf('K' to "♔",'Q' to "♕",'R' to "♖",'B' to "♗",'N' to "♘",'P' to "♙",
'k' to "♚",'q' to "♛",'r' to "♜",'b' to "♝",'n' to "♞",'p' to "♟")

@Composable
fun ChessBoardGame() {
    val game=remember { ChessGame() }
    val context=LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<Pair<String,String>?>(null) }
    var finished by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Белые ходят первыми. Нажми на фигуру, затем на подсвеченную клетку.") }
    val position=remember(version){game.position}
    val legal=remember(version){game.legalMoves()}
    val targets=legal.filter{it.from==selected}.map{it.to}.toSet()
    fun move(m:ChessMove){
        try{
            val result=game.play(m)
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
        Text("Игра вдвоём на одном телефоне",color=Color.White)
        Text("Игра против Stockfish будет добавлена отдельно.",color=Color.LightGray,fontSize=13.sp)
        Column(Modifier.fillMaxWidth()) {
            for(row in 0..7) {
                Row(Modifier.fillMaxWidth()) {
                    for(file in 0..7) {
                        val sq= ""+('a'+file)+(8-row)
                        val piece=position.squares[row*8+file]
                        val bg=when {
                            sq==selected -> Color(0xFFE9B751)
                            sq in targets -> Color(0xFF67BA82)
                            (row+file)%2==0 -> Color(0xFFE2DDD5)
                            else -> Color(0xFF89838B)
                        }
                        Box(Modifier.weight(1f).aspectRatio(1f).background(bg).clickable(enabled=!finished) {
                            if(piece!=null && (piece.isUpperCase()==(position.activeColor=='w')))selected=sq
                            else if(selected!=null){
                                val options=legal.filter{it.from==selected&&it.to==sq}
                                if(options.size>1)pending=selected!! to sq
                                else if(options.isNotEmpty())move(options.first())
                                else {selected=null;message="Выбери подсвеченную клетку."}
                            }
                        },contentAlignment=Alignment.Center) {
                            Text(glyphs[piece]?: "",fontSize=29.sp,color=if(piece?.isUpperCase()==true)Color.White else Color.Black)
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
            Button(onClick={game.reset();version++;selected=null;pending=null;finished=false;message="Новая партия. Ход белых."},modifier=Modifier.weight(1f)){Text("Новая партия")}
            OutlinedButton(onClick={if(game.undo()){version++;selected=null;pending=null;finished=false;message="Ход отменён."}},modifier=Modifier.weight(1f)){Text("← Отменить")}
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
