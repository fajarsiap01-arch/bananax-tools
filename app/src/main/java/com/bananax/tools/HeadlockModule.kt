package com.bananax.tools
import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.random.Random
class HeadlockModule(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("bx_hl", Context.MODE_PRIVATE)
    private var assist: View? = null
    private var wm: WindowManager? = null
    private var pct = 3
    private var active = false
    fun setLevel(level: Int) {
        pct = when (level) { 0 -> 3; 1 -> 6; 2 -> 12; else -> 3 }
        prefs.edit().putInt("pct", pct).apply()
        ShizukuBridge.run("echo pct=$pct > /data/local/tmp/bananax_hl.cfg")
    }
    fun enable(manager: WindowManager, on: Boolean) {
        wm = manager; active = on
        if (on && assist == null) attach() else if (!on) detach()
    }
    private fun attach() {
        val v = object : View(ctx) {
            override fun onTouchEvent(e: MotionEvent): Boolean {
                if (active && Random.nextInt(100) < pct) {
                    ShizukuBridge.run("input swipe ${e.rawX.toInt()} ${e.rawY.toInt()} ${e.rawX.toInt()} ${(e.rawY - 3).toInt()} 15")
                }
                return false
            }
        }
        val lp = WindowManager.LayoutParams(1, 1, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, PixelFormat.TRANSLUCENT)
        wm?.addView(v, lp); assist = v
    }
    private fun detach() { assist?.let { try { wm?.removeView(it) } catch (_: Exception) {} }; assist = null }
}
