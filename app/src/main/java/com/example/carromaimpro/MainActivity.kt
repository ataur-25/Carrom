package com.example.carromaimpro

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val captureRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
            setBackgroundColor(0xFF080D18.toInt())
        }
        val title = TextView(this).apply {
            text = "CARROM AIM PRO"
            textSize = 26f
            setTextColor(0xFFEAF6FF.toInt())
        }
        val info = TextView(this).apply {
            text = "Floating practice overlay • Android 10–16\n\nOpen Carrom Pool first, then return here and start the panel. For live screen analysis, approve screen capture."
            textSize = 15f
            setTextColor(0xFFB8C7D9.toInt())
            setPadding(0, 24, 0, 24)
        }
        val overlay = Button(this).apply {
            text = "1. Grant floating panel permission"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else Toast.makeText(this@MainActivity, "Overlay permission already granted", Toast.LENGTH_SHORT).show()
            }
        }
        val start = Button(this).apply {
            text = "2. Start Floating Aim Panel"
            setOnClickListener { startPanel() }
        }
        val stop = Button(this).apply {
            text = "Stop Floating Panel"
            setOnClickListener { stopService(Intent(this@MainActivity, AimOverlayService::class.java)) }
        }
        layout.addView(title); layout.addView(info); layout.addView(overlay); layout.addView(start); layout.addView(stop)
        setContentView(layout)
    }

    private fun startPanel() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Grant floating panel permission first", Toast.LENGTH_LONG).show()
            return
        }
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), captureRequest)
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequest && resultCode == RESULT_OK && data != null) {
            val capture = Intent(this, CaptureService::class.java).apply {
                putExtra("resultCode", resultCode)
                putExtra("data", data)
            }
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(capture) else startService(capture)
            startService(Intent(this, AimOverlayService::class.java))
            Toast.makeText(this, "Floating panel started", Toast.LENGTH_SHORT).show()
        }
    }
}
