package com.freddy.blockblast.solver

/**
 * Representasi sebuah piece sebagai daftar koordinat relatif (x, y) yang sudah ternormalisasi.
 */
data class Piece(val cells: List<Pair<Int, Int>>) {

    val w: Int get() = cells.maxOf { it.first } + 1
    val h: Int get() = cells.maxOf { it.second } + 1

    /** Menghasilkan hingga 4 variasi rotasi unik (0, 90, 180, 270 derajat). */
    fun rotations(): List<Piece> {
        val list = mutableListOf<Piece>()
        var current = this.normalized()
        repeat(4) {
            list.add(current)
            val curH = current.h
            current = Piece(current.cells.map { (x, y) -> (curH - 1 - y) to x }).normalized()
        }
        return list.distinctBy { it.cells.toSet() }
    }

    private fun normalized(): Piece {
        val minX = cells.minOf { it.first }
        val minY = cells.minOf { it.second }
        return Piece(cells.map { (x, y) -> (x - minX) to (y - minY) })
    }
}
