package com.karetskikh.chessmentor.core

import com.karetskikh.chessmentor.engine.UciProtocol
import org.junit.Assert.*
import org.junit.Test

class InitialPositionRegressionTest {
    private val fen="4k3/8/8/8/8/8/8/4K2R w K - 0 12"

    @Test fun customPositionExportsBeforeAnyMove() {
        val game=ChessGame(BoardPosition.fromFen(fen))
        assertTrue(PgnExporter.export(game).contains("[FEN \"$fen\"]"))
        assertEquals("position fen $fen",UciProtocol.positionCommand(game))
        assertTrue(PgnExporter.export(game).endsWith("*"))
    }

    @Test fun undoAndResetKeepOriginalPosition() {
        val game=ChessGame(BoardPosition.fromFen(fen))
        game.play(ChessMove("e1","g1"))
        assertTrue(game.undo())
        assertEquals(fen,game.position.toFen())
        game.play(ChessMove("e1","g1"))
        game.reset()
        assertEquals(fen,game.position.toFen())
        assertEquals(emptyList<String>(),game.uciHistory())
        assertEquals("position fen $fen",UciProtocol.positionCommand(game))
    }

    @Test fun blackToMoveWithoutHistoryUsesFullmoveNumber() {
        val start="4k3/8/8/8/8/8/8/4K2R b K - 0 7"
        val game=ChessGame(BoardPosition.fromFen(start))
        game.play(ChessMove("e8","e7"))
        assertTrue(PgnExporter.export(game).contains("7... Ke7 *"))
    }
}
