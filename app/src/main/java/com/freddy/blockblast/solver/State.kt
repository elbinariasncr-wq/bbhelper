package com.freddy.blockblast.solver

/**
 * Representasi satu state pencarian pada beam search.
 */
data class State(
    val board: Array<IntArray>,
    val moves: List<Placement>,
    val score: Double
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is State) return false
        return board.contentDeepEquals(other.board) && moves == other.moves && score == other.score
    }

    override fun hashCode(): Int {
        var result = board.contentDeepHashCode()
        result = 31 * result + moves.hashCode()
        result = 31 * result + score.hashCode()
        return result
    }
}
