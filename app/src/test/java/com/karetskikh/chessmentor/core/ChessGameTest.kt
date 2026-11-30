package com.karetskikh.chessmentor.core

import org.junit.Assert.*
import org.junit.Test

class ChessGameTest {
    private fun game(fen:String)=ChessGame(BoardPosition.fromFen(fen))
    @Test fun sanHistoryAndUndo() {
        val g=ChessGame()
        g.play(ChessMove("e2","e4"))
        g.play(ChessMove("e7","e5"))
        g.play(ChessMove("g1","f3"))
        assertEquals(listOf("e4","e5","Nf3"),g.sanHistory())
        assertEquals(listOf("e2e4","e7e5","g1f3"),g.uciHistory())
        g.undo()
        assertEquals(listOf("e4","e5"),g.sanHistory())
    }
    @Test fun sanCastlingAndCheckmate() {
        val castle=game("4k3/8/8/8/8/8/8/4K2R w K - 0 1")
        castle.play(ChessMove("e1","g1"))
        assertEquals("O-O",castle.sanHistory().last())
        val g=ChessGame()
        g.play(ChessMove("f2","f3"))
        g.play(ChessMove("e7","e5"))
        g.play(ChessMove("g2","g4"))
        g.play(ChessMove("d8","h4"))
        assertEquals("Qh4#",g.sanHistory().last())
    }
    @Test fun openingAndTurn() {
        val g=ChessGame()
        assertEquals(20,g.legalMoves().size)
        g.play(ChessMove("e2","e4"))
        assertEquals('b',g.position.activeColor)
        assertEquals("e3",g.position.enPassant)
        assertEquals('P',g.position.pieceAt(4,3))
        assertTrue(g.undo())
        assertEquals(BoardPosition.INITIAL_FEN,g.position.toFen())
    }
    @Test fun foolsMate() {
        val g=ChessGame()
        g.play(ChessMove("f2","f3"))
        g.play(ChessMove("e7","e5"))
        g.play(ChessMove("g2","g4"))
        val r=g.play(ChessMove("d8","h4"))
        assertTrue(r.check)
        assertTrue(r.mate)
        assertFalse(r.stalemate)
    }
    @Test fun kingCannotEnterCheck() {
        val g=game("4r1k1/8/8/8/8/8/8/4K3 w - - 0 1")
        assertFalse(g.legalMoves().contains(ChessMove("e1","e2")))
    }
    @Test fun castleThroughAttackForbidden() {
        val g=game("4kr2/8/8/8/8/8/8/4K2R w K - 0 1")
        assertFalse(g.legalMoves().contains(ChessMove("e1","g1")))
    }
    @Test fun castleMovesRook() {
        val g=game("4k3/8/8/8/8/8/8/4K2R w K - 0 1")
        assertTrue(g.legalMoves().contains(ChessMove("e1","g1")))
        g.play(ChessMove("e1","g1"))
        assertEquals('R',g.position.pieceAt(5,0))
    }
    @Test fun enPassant() {
        val g=game("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")
        assertTrue(g.legalMoves().contains(ChessMove("e5","d6")))
        g.play(ChessMove("e5","d6"))
        assertNull(g.position.pieceAt(3,4))
        assertEquals('P',g.position.pieceAt(3,5))
    }
    @Test fun fourPromotions() {
        val g=game("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        for(piece in "qrbn")assertTrue(g.legalMoves().contains(ChessMove("a7","a8",piece)))
        g.play(ChessMove("a7","a8",'n'))
        assertEquals('N',g.position.pieceAt(0,7))
    }
    @Test fun threefoldRepetitionCanBeClaimed() {
        val g=ChessGame()
        repeat(2) {
            g.play(ChessMove("g1","f3"))
            g.play(ChessMove("g8","f6"))
            g.play(ChessMove("f3","g1"))
            g.play(ChessMove("f6","g8"))
        }
        assertEquals(3,g.repetitionCount())
        assertTrue(g.canClaimDraw())
    }
    @Test fun fivefoldRepetitionIsAutomatic() {
        val g=ChessGame()
        repeat(4) {
            g.play(ChessMove("g1","f3"))
            g.play(ChessMove("g8","f6"))
            g.play(ChessMove("f3","g1"))
            g.play(ChessMove("f6","g8"))
        }
        assertEquals("Пятикратное повторение позиции",g.automaticDrawReason())
    }
    @Test fun fiftyAndSeventyFiveMoveRules() {
        val g=game("4k3/8/8/8/8/8/8/4K2R w - - 100 51")
        assertTrue(g.canClaimDraw())
        val g75=game("4k3/8/8/8/8/8/8/4K2R w - - 150 76")
        assertEquals("Правило 75 ходов",g75.automaticDrawReason())
    }
    @Test fun insufficientMaterial() {
        assertTrue(game("4k3/8/8/8/8/8/8/4K3 w - - 0 1").insufficientMaterial())
        assertTrue(game("4k3/8/8/8/8/8/8/3NK3 w - - 0 1").insufficientMaterial())
        assertFalse(game("4k3/8/8/8/8/8/8/3RK3 w - - 0 1").insufficientMaterial())
    }
    @Test fun rejectFakeEnPassantCapture() {
        val g=game("4k3/8/8/4P3/8/8/8/4K3 w - d6 0 1")
        assertFalse(g.legalMoves().contains(ChessMove("e5","d6")))
    }
    @Test fun stalemate() {
        val g=game("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertTrue(g.legalMoves().isEmpty())
        assertFalse(g.inCheck())
    }
}
