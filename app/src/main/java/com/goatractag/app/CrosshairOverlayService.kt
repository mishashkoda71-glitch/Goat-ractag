package com.goatractag.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.roundToInt

class CrosshairOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var crosshairView: CrosshairView? = null
    private var handleView: MoveHandleView? = null
    private var crosshairParams: WindowManager.LayoutParams? = null
    private var handleParams: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        val channelId = "goat_ractag_overlay"
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(channelId, "GOAT RACTAG overlay", NotificationManager.IMPORTANCE_LOW)
        )
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("GOAT RACTAG")
            .setContentText("Плавающий прицел активен")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
        startForeground(4103, notification)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("goat_ractag_profile", MODE_PRIVATE)
        val density = resources.displayMetrics.density
        val dotSize = (48 * density).roundToInt()
        val radius = (prefs.getFloat("crosshair_size", 8f) * density).coerceIn(3f, 24f)

        val dot = CrosshairView(this, radius, dotSize)
        val dotParams = WindowManager.LayoutParams(
            dotSize, dotSize,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.getInt("crosshair_x", resources.displayMetrics.widthPixels / 2 - dotSize / 2).coerceAtLeast(0)
            y = prefs.getInt("crosshair_y", resources.displayMetrics.heightPixels / 2 - dotSize / 2).coerceAtLeast(0)
        }
        windowManager.addView(dot, dotParams)
        crosshairView = dot
        crosshairParams = dotParams

        // This small handle is the only touchable overlay; the crosshair itself never blocks game input.
        val handle = MoveHandleView(this)
        val handleSize = (52 * density).roundToInt()
        val handleLp = WindowManager.LayoutParams(
            handleSize, handleSize,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (resources.displayMetrics.widthPixels - handleSize - 12 * density).roundToInt().coerceAtLeast(0)
            y = (resources.displayMetrics.heightPixels - handleSize - 140 * density).roundToInt().coerceAtLeast(0)
        }
        handle.onDrag = { rawX, rawY ->
            val lp = crosshairParams
            if (lp != null) {
                lp.x = (rawX - dotSize / 2f).roundToInt().coerceAtLeast(0)
                lp.y = (rawY - dotSize / 2f).roundToInt().coerceAtLeast(0)
                try { windowManager.updateViewLayout(dot, lp) } catch (_: IllegalArgumentException) { }
                prefs.edit().putInt("crosshair_x", lp.x).putInt("crosshair_y", lp.y).apply()
            }
        }
        windowManager.addView(handle, handleLp)
        handleView = handle
        handleParams = handleLp
    }

    override fun onDestroy() {
        handleView?.let { try { windowManager.removeView(it) } catch (_: Exception) { } }
        crosshairView?.let { try { windowManager.removeView(it) } catch (_: Exception) { } }
        handleView = null
        crosshairView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class CrosshairView(service: CrosshairOverlayService, private val radius: Float, private val dotSize: Int) : View(service) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(181, 138, 255)
            style = Paint.Style.FILL
            setShadowLayer(5f, 0f, 0f, Color.BLACK)
        }
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(dotSize, dotSize)
        }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawCircle(width / 2f, height / 2f, radius, paint)
        }
    }

    private class MoveHandleView(service: CrosshairOverlayService) : View(service) {
        private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 35, 25, 48)
            style = Paint.Style.FILL
        }
        private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(214, 184, 255)
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
        }
        private var downRawX = 0f
        private var downRawY = 0f
        var onDrag: ((Float, Float) -> Unit)? = null

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val bounds = RectF(4f, 4f, width - 4f, height - 4f)
            canvas.drawRoundRect(bounds, 16f, 16f, backgroundPaint)
            val cx = width / 2f
            val cy = height / 2f
            canvas.drawLine(cx - 9f, cy, cx + 9f, cy, linePaint)
            canvas.drawLine(cx, cy - 9f, cx, cy + 9f, linePaint)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = event.rawX
                    downRawY = event.rawY
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    onDrag?.invoke(event.rawX, event.rawY)
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> return true
            }
            return true
        }
    }
}
