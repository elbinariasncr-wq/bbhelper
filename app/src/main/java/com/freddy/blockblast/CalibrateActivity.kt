package com.freddy.blockblast

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.freddy.blockblast.vision.Calib
import kotlin.math.max
import kotlin.math.min

/**
 * Activity fullscreen transparan untuk kalibrasi 2-tap sudut kiri-atas dan kanan-bawah board.
 */
class CalibrateActivity : AppCompatActivity() {

    private var tlX: Float? = null
    private var tlY: Float? = null
    private var previewX: Float? = null
    private var previewY: Float? = null

    private lateinit var tvHint: TextView
    private lateinit var guideView: CalibGuideView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calibrate)

        val root = findViewById<FrameLayout>(R.id.calibrateRoot)
        tvHint = findViewById(R.id.tvHint)
        guideView = CalibGuideView(this)
        root.addView(guideView, 0)

        findViewById<Button>(R.id.btnReset).setOnClickListener {
            tlX = null
            tlY = null
            previewX = null
            previewY = null
            tvHint.setText(R.string.calib_hint_tl)
            guideView.invalidate()
        }

        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            finish()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_MOVE && tlX != null) {
            previewX = event.rawX
            previewY = event.rawY
            guideView.invalidate()
            return true
        }
        if (event.action == MotionEvent.ACTION_UP) {
            val x = event.rawX
            val y = event.rawY
            val firstX = tlX
            val firstY = tlY
            if (firstX == null || firstY == null) {
                tlX = x
                tlY = y
                previewX = x
                previewY = y
                tvHint.setText(R.string.calib_hint_br)
                guideView.invalidate()
            } else {
                val l = min(firstX, x)
                val t = min(firstY, y)
                val r = max(firstX, x)
                val b = max(firstY, y)
                Calib.save(this, l, t, r, b)
                finish()
            }
            return true
        }
        return super.onTouchEvent(event)
    }

    private inner class CalibGuideView(ctx: Context) : View(ctx) {
        private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GREEN
            strokeWidth = 4f
            style = Paint.Style.STROKE
        }
        private val rectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x3334C759
            style = Paint.Style.FILL
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val x1 = tlX ?: return
            val y1 = tlY ?: return
            canvas.drawLine(x1 - 40f, y1, x1 + 40f, y1, linePaint)
            canvas.drawLine(x1, y1 - 40f, x1, y1 + 40f, linePaint)

            val x2 = previewX ?: return
            val y2 = previewY ?: return
            val l = min(x1, x2)
            val t = min(y1, y2)
            val r = max(x1, x2)
            val b = max(y1, y2)
            canvas.drawRect(l, t, r, b, rectPaint)
            canvas.drawRect(l, t, r, b, linePaint)
        }
    }
}
