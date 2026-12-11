package com.example.carromaimpro

import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class AimOverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var guide: AimGuideView? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(0xEE101B2B.toInt())
        }
        val heading = TextView(this).apply {
            text = "CARROM AIM PRO  ⋮"
            textSize = 15f
            setTextColor(Color.WHITE)
        }
        val status = TextView(this).apply {
            text = "Practice guide: set two points"
            textSize = 11f
            setTextColor(0xFF9CCBEB.toInt())
        }
        val setOrigin = TextView(this).apply {
            text = "SET STRIKER POINT"
            setTextColor(0xFF38BDF8.toInt()); setPadding(0, 12, 0, 8)
            setOnClickListener { guide?.mode = AimGuideView.Mode.ORIGIN; status.text = "Tap the striker center on screen" }
        }
        val setTarget = TextView(this).apply {
            text = "SET TARGET POINT"
            setTextColor(0xFF38BDF8.toInt()); setPadding(0, 8, 0, 8)
            setOnClickListener { guide?.mode = AimGuideView.Mode.TARGET; status.text = "Tap the intended pocket / target" }
        }
        val hide = TextView(this).apply {
            text = "HIDE PANEL"
            setTextColor(0xFFFFB4A9.toInt()); setPadding(0, 8, 0, 0)
            setOnClickListener { root.visibility = View.GONE }
        }
        root.addView(heading); root.addView(status); root.addView(setOrigin); root.addView(setTarget); root.addView(hide)
        val type = if (android.os.Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 18; y = 140 }
        root.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f; var sy = 0f; var px = 0; var py = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_DOWN) { sx=e.rawX; sy=e.rawY; px=params.x; py=params.y; return true }
                if (e.action == MotionEvent.ACTION_MOVE) { params.x=px-(e.rawX-sx).toInt(); params.y=py+(e.rawY-sy).toInt(); wm.updateViewLayout(root, params); return true }
                return false
            }
        })
        panel = root
        wm.addView(root, params)

        guide = AimGuideView(this)
        val gp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(guide, gp)
    }

    override fun onDestroy() {
        panel?.let { runCatching { wm.removeView(it) } }
        guide?.let { runCatching { wm.removeView(it) } }
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}

class AimGuideView(context: android.content.Context) : View(context) {
    enum class Mode { ORIGIN, TARGET }
    var mode = Mode.ORIGIN
    private var origin: Pair<Float, Float>? = null
    private var target: Pair<Float, Float>? = null
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF38BDF8.toInt(); strokeWidth = 5f; style = Paint.Style.STROKE }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD166.toInt(); style = Paint.Style.FILL }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 30f }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val a = origin; val b = target
        if (a != null) canvas.drawCircle(a.first, a.second, 12f, dot)
        if (a != null && b != null) {
            canvas.drawLine(a.first, a.second, b.first, b.second, line)
            canvas.drawCircle(b.first, b.second, 10f, dot)
            val angle = Math.toDegrees(atan2((b.second-a.second).toDouble(), (b.first-a.first).toDouble()))
            canvas.drawText("Aim angle: ${"%.1f".format(angle)}°", 30f, height - 50f, text)
        }
        if (mode == Mode.ORIGIN) canvas.drawText("Tap striker center", 30f, 80f, text)
        else canvas.drawText("Tap target point", 30f, 80f, text)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            if (mode == Mode.ORIGIN) { origin = event.x to event.y; mode = Mode.TARGET }
            else { target = event.x to event.y; mode = Mode.ORIGIN }
            invalidate()
            return true
        }
        return true
    }
}
