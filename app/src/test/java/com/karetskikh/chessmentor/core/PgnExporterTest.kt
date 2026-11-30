package com.karetskikh.chessmentor.core

import org.junit.Assert.*
import org.junit.Test

class PgnExporterTest {
    @Test fun openingMoves() {
        val game=ChessGame()
        game.play(ChessMove("e2","e4"))
        game.play(ChessMove("e7","e5"))
        game.play(ChessMove("g1","f3"))
        val pgn=PgnExporter.export(game)
        assertTrue(pgn.contains("1. e4 e5 2. Nf3 *"))
        assertTrue(pgn.contains("[Result \"*\"]"))
    }
    @Test fun checkmateResult() {
        val game=ChessGame()
        listOf("f2f3","e7e5","g2g4","d8h4").forEach {
            game.play(ChessMove(it.take(2),it.substring(2,4)))
        }
        assertTrue(PgnExporter.export(game).endsWith("Qh4# 0-1"))
    }
    @Test fun customFenHeaders() {
        val game=ChessGame(BoardPosition.fromFen("4k3/8/8/8/8/8/8/4K2R w K - 0 1"))
        game.play(ChessMove("e1","g1"))
        val pgn=PgnExporter.export(game)
        assertTrue(pgn.contains("[SetUp \"1\"]"))
        assertTrue(pgn.contains("[FEN \"4k3/8/8/8/8/8/8/4K2R w K - 0 1\"]"))
        assertTrue(pgn.contains("1. O-O *"))
    }
}
