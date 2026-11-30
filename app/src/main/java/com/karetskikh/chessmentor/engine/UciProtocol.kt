package com.karetskikh.chessmentor.engine

import com.karetskikh.chessmentor.core.BoardPosition
import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove

/** Pure Kotlin UCI command and response handling. Does not start or bundle an engine. */
object UciProtocol {
    private val movePattern=Regex("[a-h][1-8][a-h][1-8][qrbn]?")
    fun parseMove(value:String):ChessMove? {
        if(!movePattern.matches(value))return null
        return ChessMove(value.substring(0,2),value.substring(2,4),value.getOrNull(4))
    }
    fun positionCommand(game:ChessGame):String {
        val first=game.initialPosition.toFen()
        val prefix=if(first==BoardPosition.INITIAL_FEN) "position startpos" else "position fen $first"
        val moves=game.uciHistory()
        return prefix+if(moves.isEmpty())"" else " moves "+moves.joinToString(" ")
    }
    enum class Difficulty(val skill:Int,val moveTimeMs:Int) {
        BEGINNER(0,250),
        INTERMEDIATE(8,650),
        ADVANCED(18,1500)
    }
    fun difficultyCommands(level:Difficulty):List<String> = listOf(
        "setoption name Threads value 1",
        "setoption name Hash value 16",
        "setoption name Skill Level value ${level.skill}"
    )
    fun searchCommands(game:ChessGame,moveTimeMs:Int=1000):List<String> {
        require(moveTimeMs in 50..60000) { "Move time must be between 50 and 60000 ms" }
        return listOf(positionCommand(game),"go movetime $moveTimeMs")
    }
    fun parseBestMove(line:String,game:ChessGame):ChessMove? {
        val tokens=line.trim().split(Regex("\\s+"))
        if(tokens.size<2 || tokens[0]!="bestmove")return null
        val move=parseMove(tokens[1])?:return null
        return move.takeIf{it in game.legalMoves()}
    }
    data class Evaluation(val depth:Int?,val centipawns:Int?,val mateIn:Int?,val principalVariation:List<ChessMove>)
    fun parseInfo(line:String):Evaluation? {
        val parts=line.trim().split(Regex("\\s+"))
        if(parts.firstOrNull()!="info")return null
        val depth=parts.indexOf("depth").takeIf{it>=0}?.let{parts.getOrNull(it+1)?.toIntOrNull()}
        val scoreIndex=parts.indexOf("score")
        val scoreType=if(scoreIndex>=0)parts.getOrNull(scoreIndex+1) else null
        val score=if(scoreIndex>=0)parts.getOrNull(scoreIndex+2)?.toIntOrNull() else null
        val pvIndex=parts.indexOf("pv")
        val pv=if(pvIndex>=0)parts.drop(pvIndex+1).mapNotNull(::parseMove) else emptyList()
        if(depth==null && score==null && pv.isEmpty())return null
        return Evaluation(depth,if(scoreType=="cp")score else null,if(scoreType=="mate")score else null,pv)
    }
}
