package com.karetskikh.chessmentor.core

/** Exports a game to standard portable game notation (PGN). */
object PgnExporter {
    fun export(game: ChessGame): String {
        val moves = game.legalMoves()
        val result = when {
            moves.isEmpty() && game.inCheck() -> if(game.position.activeColor=='w') "0-1" else "1-0"
            moves.isEmpty() || game.automaticDrawReason()!=null -> "1/2-1/2"
            else -> "*"
        }
        val initial = game.history.firstOrNull()
        val start = initial?.fullmoveNumber ?: 1
        val blackStarts = initial?.activeColor=='b'
        val headers = mutableListOf(
            "[Event \"Chess Mentor AI\"]",
            "[Site \"Offline\"]",
            "[Result \"$result\"]"
        )
        if(initial!=null && initial.toFen()!=BoardPosition.INITIAL_FEN) {
            headers.add("[SetUp \"1\"]")
            headers.add("[FEN \"${initial.toFen()}\"]")
        }
        val notation = mutableListOf<String>()
        for((i,san) in game.sanHistory().withIndex()) {
            val ply=i+(if(blackStarts)1 else 0)
            val number=start+ply/2
            notation.add(when {
                ply%2==0 -> "$number. $san"
                i==0 -> "$number... $san"
                else -> san
            })
        }
        notation.add(result)
        return headers.joinToString("\n")+"\n\n"+notation.joinToString(" ")
    }
}
