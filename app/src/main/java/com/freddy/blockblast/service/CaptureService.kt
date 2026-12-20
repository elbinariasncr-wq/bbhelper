package com.freddy.blockblast.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.freddy.blockblast.R
import com.freddy.blockblast.overlay.OverlayView
import com.freddy.blockblast.solver.Solver
import com.freddy.blockblast.vision.BoardRecognizer
import com.freddy.blockblast.vision.Calib
import com.freddy.blockblast.vision.PieceRecognizer

/**
 * Foreground service untuk menangkap layar via MediaProjection dan menampilkan overlay solusi.
 */
class CaptureService : Service() {

    companion object {
        const val ACTION_STOP = "com.freddy.blockblast.ACTION_STOP"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        private const val CHANNEL_ID = "capture"
        private const val NOTIF_ID = 1
        private const val TAG = "BBHelper"
    }

    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var reader: ImageReader? = null
    private var overlay: OverlayView? = null
    private var windowManager: WindowManager? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private var lastHash = 0
    private var stableCount = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        Calib.load(this)
        startForeground(NOTIF_ID, buildNotification())

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
            ?: Activity.RESULT_CANCELED
        val data: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }

        if (resultCode != Activity.RESULT_OK || data == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        setupCaptureAndOverlay(resultCode, data)
        return START_STICKY
    }

    private fun setupCaptureAndOverlay(resultCode: Int, data: Intent) {
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = mgr.getMediaProjection(resultCode, data)

        val metrics = resources.displayMetrics
        val w = metrics.widthPixels
        val h = metrics.heightPixels
        val dpi = metrics.densityDpi

        reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2).apply {
            setOnImageAvailableListener({ ir ->
                val img = ir.acquireLatestImage() ?: return@setOnImageAvailableListener
                try {
                    val bmp = imageToBitmap(img, w, h)
                    processFrame(bmp)
                    bmp.recycle()
                } finally {
                    img.close()
                }
            }, mainHandler)
        }

        virtualDisplay = projection?.createVirtualDisplay(
            "BlockBlastCapture",
            w,
            h,
            dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader?.surface,
            null,
            mainHandler
        )

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlay = OverlayView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        windowManager?.addView(overlay, params)
    }

    private fun imageToBitmap(image: Image, w: Int, h: Int): Bitmap {
        val plane = image.planes[0]
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.copyPixelsFromBuffer(plane.buffer)
        return bmp
    }

    private fun processFrame(bmp: Bitmap) {
        val board = BoardRecognizer.read(bmp) ?: return
        val hash = board.contentDeepHashCode()
        if (hash == lastHash) {
            stableCount++
        } else {
            stableCount = 0
            lastHash = hash
        }
        if (stableCount < 2) return

        val pieces = PieceRecognizer.read(bmp) ?: return
        val moves = Solver.solve(board, pieces)
        overlay?.update(moves, board, pieces)
        Log.d(TAG, "board=\n${boardToString(board)}\nmoves=$moves")
    }

    private fun boardToString(board: Array<IntArray>): String =
        board.joinToString("\n") { row -> row.joinToString("") { if (it == 1) "#" else "." } }

    private fun buildNotification(): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        nm.createNotificationChannel(channel)

        val stopIntent = Intent(this, CaptureService::class.java).apply { action = ACTION_STOP }
        val stopPending = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .addAction(0, getString(R.string.notif_stop), stopPending)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        projection?.stop()
        virtualDisplay?.release()
        reader?.close()
        overlay?.let { v -> windowManager?.removeView(v) }
        projection = null
        virtualDisplay = null
        reader = null
        overlay = null
        super.onDestroy()
    }
}
