package com.freddy.blockblast.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.freddy.blockblast.solver.Piece
import com.freddy.blockblast.solver.Placement
import com.freddy.blockblast.vision.Calib

/**
 * View transparan di atas layar game untuk menggambar highlight posisi terbaik.
 */
class OverlayView(ctx: Context) : View(ctx) {

    private var moves: List<Placement> = emptyList()
    private var board: Array<IntArray>? = null
    private var pieces: List<Piece> = emptyList()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = intArrayOf(
        0x8034C759.toInt(),
        0x803498DB.toInt(),
        0x80F1C40F.toInt()
    )

    /** Memperbarui data solusi yang akan digambar lalu memicu redraw. */
    fun update(m: List<Placement>, b: Array<IntArray>, p: List<Piece>) {
        moves = m
        board = b
        pieces = p
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!Calib.isReady()) return
        val cw = Calib.cellW
        val ch = Calib.cellH

        for (mv in moves) {
            if (mv.cells.isEmpty()) continue
            val fillColor = colors[mv.pieceIdx % 3]
            val strokeColor = fillColor or 0xFF000000.toInt()

            paint.style = Paint.Style.FILL
            paint.color = fillColor
            for ((cx, cy) in mv.cells) {
                val l = Calib.boardLeft + cx * cw
                val t = Calib.boardTop + cy * ch
                canvas.drawRoundRect(l + 4f, t + 4f, l + cw - 4f, t + ch - 4f, 12f, 12f, paint)
            }

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f
            paint.color = strokeColor
            for ((cx, cy) in mv.cells) {
                val l = Calib.boardLeft + cx * cw
                val t = Calib.boardTop + cy * ch
                canvas.drawRoundRect(l + 4f, t + 4f, l + cw - 4f, t + ch - 4f, 12f, 12f, paint)
            }

            paint.style = Paint.Style.FILL
            paint.color = Color.WHITE
            paint.textSize = cw * 0.5f
            paint.textAlign = Paint.Align.CENTER
            val first = mv.cells.first()
            val tx = Calib.boardLeft + (first.first + 0.5f) * cw
            val ty = Calib.boardTop + (first.second + 0.5f) * ch + paint.textSize / 3f
            canvas.drawText("${mv.pieceIdx + 1}", tx, ty, paint)
        }
    }
}
