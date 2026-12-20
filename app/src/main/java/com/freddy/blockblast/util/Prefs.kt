package com.freddy.blockblast.util

import android.content.Context
import android.content.SharedPreferences

/**
 * Wrapper sederhana untuk mengakses SharedPreferences aplikasi.
 */
object Prefs {

    const val PREFS_CALIB = "calib"
    const val KEY_FIRST_RUN = "first_run"

    private fun prefs(ctx: Context, name: String): SharedPreferences =
        ctx.getSharedPreferences(name, Context.MODE_PRIVATE)

    /** Membaca nilai Float dari SharedPreferences. */
    fun getFloat(ctx: Context, name: String, key: String, default: Float = 0f): Float =
        prefs(ctx, name).getFloat(key, default)

    /** Menyimpan nilai Float ke SharedPreferences. */
    fun setFloat(ctx: Context, name: String, key: String, value: Float) {
        prefs(ctx, name).edit().putFloat(key, value).apply()
    }

    /** Membaca nilai Boolean dari SharedPreferences. */
    fun getBoolean(ctx: Context, name: String, key: String, default: Boolean = false): Boolean =
        prefs(ctx, name).getBoolean(key, default)

    /** Menyimpan nilai Boolean ke SharedPreferences. */
    fun setBoolean(ctx: Context, name: String, key: String, value: Boolean) {
        prefs(ctx, name).edit().putBoolean(key, value).apply()
    }

    /** Membaca nilai String dari SharedPreferences. */
    fun getString(ctx: Context, name: String, key: String, default: String = ""): String =
        prefs(ctx, name).getString(key, default) ?: default

    /** Menyimpan nilai String ke SharedPreferences. */
    fun setString(ctx: Context, name: String, key: String, value: String) {
        prefs(ctx, name).edit().putString(key, value).apply()
    }
}
