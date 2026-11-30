package com.karetskikh.chessmentor.data

import android.content.Context
import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.engine.UciProtocol

/**
 * Offline save for an unfinished game. UCI moves are replayed through chess rules,
 * so corrupt or illegal saved data never becomes an active position.
 */
class LocalGameStore(context:Context) {
    private val prefs=context.applicationContext.getSharedPreferences("chess_game_v1",Context.MODE_PRIVATE)

    fun restore():ChessGame {
        val saved=prefs.getString("moves","").orEmpty()
        val game=ChessGame()
        if(saved.isBlank())return game
        return try {
            val moves=saved.split(' ').filter { it.isNotBlank() }
            require(moves.size<=1000)
            for(token in moves) {
                val move=UciProtocol.parseMove(token) ?:error("Invalid saved move")
                game.play(move)
            }
            game
        } catch (_:Exception) {
            clear()
            ChessGame()
        }
    }

    fun save(game:ChessGame) {
        prefs.edit().putString("moves",game.uciHistory().joinToString(" ")).apply()
    }

    fun clear() {
        prefs.edit().remove("moves").apply()
    }
}
