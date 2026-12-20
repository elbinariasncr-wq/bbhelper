package com.freddy.blockblast.vision

import android.content.Context
import com.freddy.blockblast.util.Prefs

/**
 * Menyimpan koordinat bounding box board 8x8 hasil kalibrasi layar.
 */
object Calib {

    private const val KEY_LEFT = "board_left"
    private const val KEY_TOP = "board_top"
    private const val KEY_RIGHT = "board_right"
    private const val KEY_BOTTOM = "board_bottom"

    var boardLeft: Float = 0f
    var boardTop: Float = 0f
    var boardRight: Float = 0f
    var boardBottom: Float = 0f

    val cellW: Float get() = (boardRight - boardLeft) / 8f
    val cellH: Float get() = (boardBottom - boardTop) / 8f

    /** Memuat koordinat kalibrasi dari SharedPreferences "calib". */
    fun load(ctx: Context) {
        boardLeft = Prefs.getFloat(ctx, Prefs.PREFS_CALIB, KEY_LEFT, 0f)
        boardTop = Prefs.getFloat(ctx, Prefs.PREFS_CALIB, KEY_TOP, 0f)
        boardRight = Prefs.getFloat(ctx, Prefs.PREFS_CALIB, KEY_RIGHT, 0f)
        boardBottom = Prefs.getFloat(ctx, Prefs.PREFS_CALIB, KEY_BOTTOM, 0f)
    }

    /** Menyimpan koordinat kalibrasi ke SharedPreferences dan memperbarui memori. */
    fun save(ctx: Context, l: Float, t: Float, r: Float, b: Float) {
        boardLeft = l
        boardTop = t
        boardRight = r
        boardBottom = b
        Prefs.setFloat(ctx, Prefs.PREFS_CALIB, KEY_LEFT, l)
        Prefs.setFloat(ctx, Prefs.PREFS_CALIB, KEY_TOP, t)
        Prefs.setFloat(ctx, Prefs.PREFS_CALIB, KEY_RIGHT, r)
        Prefs.setFloat(ctx, Prefs.PREFS_CALIB, KEY_BOTTOM, b)
    }

    /** Mengembalikan true jika ukuran cell hasil kalibrasi valid (> 0). */
    fun isReady(): Boolean = cellW > 0f && cellH > 0f
}
