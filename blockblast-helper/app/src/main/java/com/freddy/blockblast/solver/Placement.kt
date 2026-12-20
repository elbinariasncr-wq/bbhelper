package com.freddy.blockblast.solver

/**
 * Menyimpan hasil penempatan satu piece pada board beserta koordinat absolut selnya.
 */
data class Placement(
    val pieceIdx: Int,
    val rot: Int,
    val x: Int,
    val y: Int,
    val cells: List<Pair<Int, Int>>
)
