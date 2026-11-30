package com.karetskikh.chessmentor.core

import org.junit.Assert.*
import org.junit.Test

class BoardPositionTest {
    @Test fun initialFenRoundTrip() {
        val p = BoardPosition.fromFen(BoardPosition.INITIAL_FEN)
        assertEquals(BoardPosition.INITIAL_FEN, p.toFen())
        assertEquals('K', p.pieceAt(4, 0))
        assertEquals('k', p.pieceAt(4, 7))
        assertEquals('P', p.pieceAt(4, 1))
        assertNull(p.pieceAt(4, 3))
    }

    @Test fun rejectMissingKing() {
        assertThrows(IllegalArgumentException::class.java) {
            BoardPosition.fromFen("8/8/8/8/8/8/8/4K3 w - - 0 1")
        }
    }

    @Test fun rejectBadRank() {
        assertThrows(IllegalArgumentException::class.java) {
            BoardPosition.fromFen("8/8/8/8/8/8/8/3K2k w - - 0 1")
        }
    }

    @Test fun rejectBadCastling() {
        assertThrows(IllegalArgumentException::class.java) {
            BoardPosition.fromFen("4k3/8/8/8/8/8/8/4K3 w KK - 0 1")
        }
    }

    @Test fun fenWithEmptyRanks() {
        val fen = "4k3/8/8/8/8/8/8/4K3 b - - 12 42"
        assertEquals(fen, BoardPosition.fromFen(fen).toFen())
    }
}
