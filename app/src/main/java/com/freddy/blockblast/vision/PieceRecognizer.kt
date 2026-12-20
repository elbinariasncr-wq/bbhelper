package com.freddy.blockblast.vision

import android.graphics.Bitmap
import com.freddy.blockblast.solver.Piece

/**
 * Mendeteksi hingga 3 piece yang tersedia di tray bawah board.
 */
object PieceRecognizer {

    /**
     * Memindai 3 slot tray di bawah board dan mengembalikan daftar Piece (0–3 elemen).
     * Mengembalikan null jika kalibrasi belum siap.
     */
    fun read(bmp: Bitmap): List<Piece>? {
        if (!Calib.isReady()) return null
        val result = mutableListOf<Piece>()
        val trayTop = Calib.boardBottom + Calib.cellH * 0.8f
        val trayH = Calib.cellH * 4f
        val slotW = (Calib.boardRight - Calib.boardLeft) / 3f
        val step = Calib.cellW * 0.9f

        for (i in 0..2) {
            val slotLeft = Calib.boardLeft + i * slotW
            val centerX = slotLeft + slotW / 2f
            val centerY = trayTop + trayH / 2f
            val cells = mutableListOf<Pair<Int, Int>>()

            for (ry in 0..4) {
                for (rx in 0..4) {
                    val px = (centerX + (rx - 2) * step).toInt()
                    val py = (centerY + (ry - 2) * step).toInt()
                    if (px !in 0 until bmp.width || py !in 0 until bmp.height) continue
                    if (BoardRecognizer.isFilled(bmp.getPixel(px, py))) {
                        cells.add(rx to ry)
                    }
                }
            }

            if (cells.isEmpty()) continue
            val minX = cells.minOf { it.first }
            val minY = cells.minOf { it.second }
            val normalized = cells.map { (it.first - minX) to (it.second - minY) }
            result.add(Piece(normalized))
        }
        return result
    }
}
