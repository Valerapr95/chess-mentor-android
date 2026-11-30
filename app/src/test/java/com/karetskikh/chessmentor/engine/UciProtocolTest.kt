package com.karetskikh.chessmentor.engine

import com.karetskikh.chessmentor.core.BoardPosition
import com.karetskikh.chessmentor.core.ChessGame
import com.karetskikh.chessmentor.core.ChessMove
import org.junit.Assert.*
import org.junit.Test

class UciProtocolTest {
    @Test fun startPositionAndMoveHistory() {
        val game=ChessGame()
        assertEquals("position startpos",UciProtocol.positionCommand(game))
        game.play(ChessMove("e2","e4"))
        game.play(ChessMove("e7","e5"))
        assertEquals("position startpos moves e2e4 e7e5",UciProtocol.positionCommand(game))
        assertEquals(listOf("position startpos moves e2e4 e7e5","go movetime 1200"),
            UciProtocol.searchCommands(game,1200))
    }
    @Test fun customFenPosition() {
        val fen="4k3/8/8/8/8/8/8/4K2R w K - 0 1"
        val game=ChessGame(BoardPosition.fromFen(fen))
        game.play(ChessMove("e1","g1"))
        assertEquals("position fen $fen moves e1g1",UciProtocol.positionCommand(game))
    }
    @Test fun rejectIllegalAndMalformedEngineMoves() {
        val game=ChessGame()
        assertNull(UciProtocol.parseBestMove("bestmove e2e5",game))
        assertNull(UciProtocol.parseBestMove("bestmove (none)",game))
        assertNull(UciProtocol.parseBestMove("info depth 12",game))
        assertEquals(ChessMove("e2","e4"),UciProtocol.parseBestMove("bestmove e2e4 ponder e7e5",game))
        assertNull(UciProtocol.parseMove("e2e4qgarbage"))
    }
    @Test fun parseEvaluationAndPrincipalVariation() {
        val eval=UciProtocol.parseInfo("info depth 17 score cp -35 nodes 500 pv e2e4 e7e5")
        assertNotNull(eval)
        assertEquals(17,eval!!.depth)
        assertEquals(-35,eval.centipawns)
        assertEquals(listOf(ChessMove("e2","e4"),ChessMove("e7","e5")),eval.principalVariation)
        val mate=UciProtocol.parseInfo("info depth 22 score mate 3 pv d8h4")
        assertEquals(3,mate?.mateIn)
        assertNull(mate?.centipawns)
    }
    @Test(expected=IllegalArgumentException::class)
    fun rejectsExcessiveThinkTime() {
        UciProtocol.searchCommands(ChessGame(),999999)
    }
}
