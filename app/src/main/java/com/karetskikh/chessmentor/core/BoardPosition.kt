package com.karetskikh.chessmentor.core

/**
 * Immutable position snapshot for the first step of the offline chess core.
 * This class validates board/FEN structure but does not yet validate move legality.
 */
data class BoardPosition(
    val squares: List<Char?>,
    val activeColor: Char,
    val castling: String,
    val enPassant: String,
    val halfmoveClock: Int,
    val fullmoveNumber: Int
) {
    init {
        require(squares.size == 64) { "Board must have 64 squares" }
        require(activeColor == 'w' || activeColor == 'b')
        require(halfmoveClock >= 0 && fullmoveNumber >= 1)
    }

    fun pieceAt(file: Int, rank: Int): Char? {
        require(file in 0..7 && rank in 0..7)
        return squares[(7 - rank) * 8 + file]
    }

    fun toFen(): String {
        val board = (0..7).joinToString("/") { row ->
            buildString {
                var empty = 0
                for (col in 0..7) {
                    val p = squares[row * 8 + col]
                    if (p == null) empty++ else {
                        if (empty > 0) append(empty)
                        empty = 0
                        append(p)
                    }
                }
                if (empty > 0) append(empty)
            }
        }
        return "$board $activeColor $castling $enPassant $halfmoveClock $fullmoveNumber"
    }

    companion object {
        const val INITIAL_FEN =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        fun fromFen(fen: String): BoardPosition {
            val fields = fen.trim().split(Regex("\\s+"))
            require(fields.size == 6) { "FEN must have six fields" }
            val rows = fields[0].split("/")
            require(rows.size == 8) { "FEN must have eight ranks" }
            val board = ArrayList<Char?>(64)
            for (row in rows) {
                var count = 0
                for (ch in row) {
                    when {
                        ch in '1'..'8' -> {
                            repeat(ch.digitToInt()) { board.add(null) }
                            count += ch.digitToInt()
                        }
                        ch in "prnbqkPRNBQK" -> {
                            board.add(ch)
                            count++
                        }
                        else -> throw IllegalArgumentException("Invalid piece in FEN")
                    }
                }
                require(count == 8) { "Invalid rank length" }
            }
            val color = fields[1].singleOrNull()
            require(color == 'w' || color == 'b') { "Invalid active color" }
            val rights = fields[2]
            require(rights == "-" || (rights.isNotEmpty() && rights.all { it in "KQkq" } && rights.toSet().size == rights.length)) {
                "Invalid castling rights"
            }
            val ep = fields[3]
            require(ep == "-" || (ep.length == 2 && ep[0] in 'a'..'h' && ep[1] in "36")) {
                "Invalid en passant square"
            }
            val half = fields[4].toIntOrNull()
            val full = fields[5].toIntOrNull()
            require(half != null && half >= 0 && full != null && full >= 1) { "Invalid move counters" }
            require(board.count { it == 'K' } == 1 && board.count { it == 'k' } == 1) {
                "FEN must contain one king per side"
            }
            return BoardPosition(board, color, rights, ep, half, full)
        }
    }
}
