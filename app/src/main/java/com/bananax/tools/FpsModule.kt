package com.bananax.tools
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Choreographer
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
class FpsModule(private val ctx: Context) {
    private var view: TextView? = null
    private var frames = 0
    private var last = 0L
    private var running = false
    fun attach(wm: WindowManager) {
        if (view != null) return
        val tv = TextView(ctx).apply { setTextColor(Color.parseColor("#FFD400")); setBackgroundColor(Color.parseColor("#99000000")); setPadding(12, 6, 12, 6); text = "Overlay FPS --" }
        val lp = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; x = 20; y = 80 }
        wm.addView(tv, lp); view = tv; running = true; frames = 0; last = 0L
        Choreographer.getInstance().postFrameCallback(object : Choreographer.FrameCallback {
            override fun doFrame(t: Long) {
                if (!running || view !== tv) return
                frames++
                if (last == 0L) last = t
                if (t - last >= 1_000_000_000L) { tv.text = "Overlay FPS $frames"; frames = 0; last = t }
                Choreographer.getInstance().postFrameCallback(this)
            }
        })
    }
    fun detach(wm: WindowManager) { running = false; view?.let { try { wm.removeView(it) } catch (_: Exception) {} }; view = null }
}
