package com.goatractag.app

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
import kotlin.math.roundToInt

class CrosshairOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var crosshairView: CrosshairView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("goat_ractag_profile", MODE_PRIVATE)
        val diameter = (prefs.getFloat("crosshair_size", 8f) * 2f).roundToInt().coerceIn(6, 64)
        val view = CrosshairView(this, diameter)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.getInt("crosshair_x", resources.displayMetrics.widthPixels / 2).coerceAtLeast(0)
            y = prefs.getInt("crosshair_y", resources.displayMetrics.heightPixels / 2).coerceAtLeast(0)
        }
        view.setInitialPosition(params.x, params.y)
        view.onMove = { x, y ->
            params.x = x.coerceAtLeast(0)
            params.y = y.coerceAtLeast(0)
            try { windowManager.updateViewLayout(view, params) } catch (_: IllegalArgumentException) { }
            prefs.edit().putInt("crosshair_x", params.x).putInt("crosshair_y", params.y).apply()
        }
        crosshairView = view
        layoutParams = params
        windowManager.addView(view, params)
    }

    override fun onDestroy() {
        crosshairView?.let {
            try { windowManager.removeView(it) } catch (_: IllegalArgumentException) { }
        }
        crosshairView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class CrosshairView(service: CrosshairOverlayService, diameter: Int) : View(service) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(181, 138, 255)
            style = Paint.Style.FILL
            setShadowLayer(5f, 0f, 0f, Color.BLACK)
        }
        private val radius = (diameter / 2f).coerceAtLeast(3f)
        private var downRawX = 0f
        private var downRawY = 0f
        private var startX = 0
        private var startY = 0
        fun setInitialPosition(x: Int, y: Int) {
            startX = x
            startY = y
        }
        var onMove: ((Int, Int) -> Unit)? = null

        init {
            val padding = (radius + 12f).roundToInt()
            val size = padding * 2
            layoutParams = WindowManager.LayoutParams(size, size)
            setLayerType(LAYER_TYPE_SOFTWARE, null)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawCircle(width / 2f, height / 2f, radius, paint)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = event.rawX
                    downRawY = event.rawY
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    onMove?.invoke(startX + (event.rawX - downRawX).roundToInt(), startY + (event.rawY - downRawY).roundToInt())
                    return true
                }
            }
            return true
        }
    }
}
