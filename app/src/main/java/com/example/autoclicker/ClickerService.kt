package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ClickerService : AccessibilityService() {
    companion object { var isRunning = false }

    private lateinit var wm: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var panel: LinearLayout
    private lateinit var target: View
    private lateinit var panelLp: WindowManager.LayoutParams
    private lateinit var targetLp: WindowManager.LayoutParams
    private lateinit var playBtn: Button
    private lateinit var info: TextView
    private var clicking = false
    private var intervalMs = 500L
    private var count = 0

    private val tick = object : Runnable {
        override fun run() {
            if (!clicking) return
            tap(); count++; refresh()
            handler.postDelayed(this, intervalMs)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun lp(w: Int, h: Int, touchable: Boolean = true) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            (if (touchable) 0 else WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START }

    override fun onServiceConnected() {
        isRunning = true
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        buildTarget(); buildPanel()
    }

    private fun buildTarget() {
        val size = dp(56)
        target = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(90, 255, 0, 0)); setStroke(dp(3), Color.RED)
            }
        }
        targetLp = lp(size, size).apply { x = dp(150); y = dp(300) }
        target.setOnTouchListener(dragger(targetLp, target))
        wm.addView(target, targetLp)
    }

    private fun buildPanel() {
        fun btn(t: String, onClick: () -> Unit) = Button(this).apply {
            text = t; minWidth = 0; minimumWidth = dp(44); setOnClickListener { onClick() }
        }
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.argb(220, 30, 30, 30)); setPadding(dp(6), dp(4), dp(6), dp(4))
        }
        val handle = TextView(this).apply { text = "☰"; textSize = 22f; setTextColor(Color.WHITE); setPadding(dp(8), 0, dp(8), 0) }
        playBtn = btn("▶") { toggle() }
        info = TextView(this).apply { setTextColor(Color.WHITE); setPadding(dp(8), 0, dp(8), 0) }
        panel.addView(handle); panel.addView(playBtn)
        panel.addView(btn("−") { changeInterval(+100) })
        panel.addView(info)
        panel.addView(btn("+") { changeInterval(-100) })
        panel.addView(btn("✕") { disableSelf() })
        panelLp = lp(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT).apply { x = dp(20); y = dp(80) }
        handle.setOnTouchListener(dragger(panelLp, panel))
        wm.addView(panel, panelLp); refresh()
    }

    private fun dragger(params: WindowManager.LayoutParams, view: View): View.OnTouchListener {
        var sx = 0; var sy = 0; var tx = 0f; var ty = 0f
        return View.OnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = params.x; sy = params.y; tx = e.rawX; ty = e.rawY }
                MotionEvent.ACTION_MOVE -> {
                    params.x = sx + (e.rawX - tx).toInt(); params.y = sy + (e.rawY - ty).toInt()
                    wm.updateViewLayout(view, params)
                }
            }
            true
        }
    }

    private fun changeInterval(delta: Int) {
        intervalMs = (intervalMs + delta).coerceIn(100L, 10_000L); refresh()
    }

    private fun refresh() { info.text = "${intervalMs}ms · $count"; playBtn.text = if (clicking) "⏸" else "▶" }

    private fun toggle() {
        clicking = !clicking
        // Mientras corre, el círculo deja pasar los toques para no bloquearse a sí mismo.
        targetLp.flags = if (clicking) targetLp.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        else targetLp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
        wm.updateViewLayout(target, targetLp)
        if (clicking) { count = 0; handler.post(tick) } else handler.removeCallbacks(tick)
        refresh()
    }

    private fun tap() {
        val loc = IntArray(2); target.getLocationOnScreen(loc)
        val path = Path().apply { moveTo(loc[0] + target.width / 2f, loc[1] + target.height / 2f) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 40)).build()
        dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        isRunning = false; clicking = false; handler.removeCallbacks(tick)
        runCatching { wm.removeView(panel); wm.removeView(target) }
        super.onDestroy()
    }
}
