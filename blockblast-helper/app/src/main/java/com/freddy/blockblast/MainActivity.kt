package com.freddy.blockblast

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.freddy.blockblast.service.CaptureService
import com.freddy.blockblast.vision.Calib

/**
 * Activity utama untuk mengelola kalibrasi, izin overlay, dan start/stop CaptureService.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private var isServiceRunning = false

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val svcIntent = Intent(this, CaptureService::class.java).apply {
                putExtra(CaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(CaptureService.EXTRA_RESULT_DATA, result.data)
            }
            ContextCompat.startForegroundService(this, svcIntent)
            isServiceRunning = true
            updateStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Calib.load(this)

        tvStatus = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnCalibrate).setOnClickListener {
            startActivity(Intent(this, CalibrateActivity::class.java))
        }

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            startHelper()
        }

        findViewById<Button>(R.id.btnStop).setOnClickListener {
            stopService(Intent(this, CaptureService::class.java))
            isServiceRunning = false
            updateStatus()
        }
    }

    override fun onResume() {
        super.onResume()
        Calib.load(this)
        updateStatus()
    }

    private fun startHelper() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }

        if (!Calib.isReady()) {
            Toast.makeText(this, R.string.toast_calibrate_first, Toast.LENGTH_SHORT).show()
            return
        }

        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projectionLauncher.launch(mgr.createScreenCaptureIntent())
    }

    private fun updateStatus() {
        tvStatus.text = when {
            isServiceRunning -> getString(R.string.status_running)
            !Calib.isReady() -> getString(R.string.status_not_calibrated)
            else -> getString(R.string.status_idle)
        }
    }
}
