package com.freddy.blockblast.vision

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Membaca kondisi board 8x8 dari Bitmap screenshot menggunakan sampling warna 3x3 per cell.
 */
object BoardRecognizer {

    /**
     * Mendeteksi array 8x8 berisi 1 (terisi) atau 0 (kosong).
     * Mengembalikan null jika kalibrasi belum siap.
     */
    fun read(bmp: Bitmap): Array<IntArray>? {
        if (!Calib.isReady()) return null
        val board = Array(8) { IntArray(8) }
        val cw = Calib.cellW
        val ch = Calib.cellH
        val marginX = cw * 0.25f
        val marginY = ch * 0.25f
        val innerW = cw - 2f * marginX
        val innerH = ch - 2f * marginY

        for (row in 0 until 8) {
            for (col in 0 until 8) {
                val cellLeft = Calib.boardLeft + col * cw + marginX
                val cellTop = Calib.boardTop + row * ch + marginY
                var filledVotes = 0

                for (sy in 0..2) {
                    for (sx in 0..2) {
                        val px = (cellLeft + (sx / 2f) * innerW).toInt()
                        val py = (cellTop + (sy / 2f) * innerH).toInt()
                        if (px in 0 until bmp.width && py in 0 until bmp.height) {
                            if (isFilled(bmp.getPixel(px, py))) {
                                filledVotes++
                            }
                        }
                    }
                }
                board[row][col] = if (filledVotes >= 5) 1 else 0
            }
        }
        return board
    }

    /** Menentukan apakah sebuah pixel termasuk blok terisi berdasarkan saturasi atau kecerahan. */
    fun isFilled(px: Int): Boolean {
        val r = Color.red(px)
        val g = Color.green(px)
        val b = Color.blue(px)
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val sat = if (max == 0) 0 else (max - min) * 100 / max
        return sat > 35 || max > 180
    }
}
