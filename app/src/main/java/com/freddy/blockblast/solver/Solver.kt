package com.freddy.blockblast.solver

/**
 * Solver beam search untuk mencari urutan penempatan piece terbaik pada board 8x8.
 */
object Solver {

    const val BEAM = 40

    /** Mencari daftar Placement terbaik untuk daftar piece yang diberikan. */
    fun solve(board: Array<IntArray>, pieces: List<Piece>): List<Placement> {
        if (pieces.isEmpty()) return emptyList()
        var beam = listOf(State(copyBoard(board), emptyList(), 0.0))

        for (idx in pieces.indices) {
            val rots = pieces[idx].rotations()
            val next = mutableListOf<State>()

            for (state in beam) {
                for (rotIdx in rots.indices) {
                    val p = rots[rotIdx]
                    for (y in 0..(8 - p.h)) {
                        for (x in 0..(8 - p.w)) {
                            if (!canPlace(state.board, p, x, y)) continue
                            val nb = copyBoard(state.board)
                            val cleared = place(nb, p, x, y)
                            val s = state.score + evaluate(nb, cleared, p)
                            val absCells = p.cells.map { (x + it.first) to (y + it.second) }
                            val move = Placement(idx, rotIdx, x, y, absCells)
                            next.add(State(nb, state.moves + move, s))
                        }
                    }
                }
            }

            if (next.isEmpty()) return beam.first().moves
            beam = next.sortedByDescending { it.score }.take(BEAM)
        }
        return beam.first().moves
    }

    private fun copyBoard(src: Array<IntArray>): Array<IntArray> =
        Array(8) { r -> src[r].clone() }

    private fun canPlace(board: Array<IntArray>, p: Piece, x: Int, y: Int): Boolean {
        for ((cx, cy) in p.cells) {
            if (board[y + cy][x + cx] != 0) return false
        }
        return true
    }

    private fun place(board: Array<IntArray>, p: Piece, x: Int, y: Int): Int {
        for ((cx, cy) in p.cells) {
            board[y + cy][x + cx] = 1
        }
        val fullRows = (0 until 8).filter { r -> (0 until 8).all { c -> board[r][c] == 1 } }
        val fullCols = (0 until 8).filter { c -> (0 until 8).all { r -> board[r][c] == 1 } }
        for (r in fullRows) {
            for (c in 0 until 8) board[r][c] = 0
        }
        for (c in fullCols) {
            for (r in 0 until 8) board[r][c] = 0
        }
        return fullRows.size + fullCols.size
    }

    private fun evaluate(board: Array<IntArray>, cleared: Int, piece: Piece): Double {
        var score = cleared * 100.0
        if (cleared >= 2) score += cleared * 50.0

        var holes = 0
        for (c in 0 until 8) {
            var seenFilled = false
            for (r in 0 until 8) {
                if (board[r][c] == 1) seenFilled = true
                else if (seenFilled) holes++
            }
        }
        score -= holes * 12.0

        for (r in 0 until 8) {
            val cnt = board[r].count { it == 1 }
            if (cnt == 7) score += 18.0 else if (cnt == 6) score += 6.0
        }
        for (c in 0 until 8) {
            var cnt = 0
            for (r in 0 until 8) if (board[r][c] == 1) cnt++
            if (cnt == 7) score += 18.0 else if (cnt == 6) score += 6.0
        }

        var freeCells = 0
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (board[r][c] == 0) {
                    freeCells++
                    continue
                }
                val rEdge = r == 0 || r == 7
                val cEdge = c == 0 || c == 7
                if (rEdge && cEdge) score += 3.0
                else if (rEdge || cEdge) score += 1.5

                val hasNeighbor = (r > 0 && board[r - 1][c] == 1) ||
                    (r < 7 && board[r + 1][c] == 1) ||
                    (c > 0 && board[r][c - 1] == 1) ||
                    (c < 7 && board[r][c + 1] == 1)
                if (!hasNeighbor) score -= 8.0
            }
        }

        if (freeCells < piece.cells.size) score -= 20.0
        return score
    }
}
