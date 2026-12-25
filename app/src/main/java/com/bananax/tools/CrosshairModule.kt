package com.bananax.tools
import android.content.Context
import android.graphics.*
import android.view.Gravity
import android.view.View
import android.view.WindowManager
class CrosshairModule(private val ctx: Context) {
    private var view: View? = null
    fun attach(wm: WindowManager, model: Int, size: Int, color: Int, opacity: Int) {
        detach(wm)
        val v = object : View(ctx) {
            override fun onDraw(c: Canvas) {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = Color.argb(opacity * 255 / 100, Color.red(color), Color.green(color), Color.blue(color))
                    strokeWidth = 3f; style = Paint.Style.STROKE
                }
                val cx = width / 2f; val cy = height / 2f
                when (model) {
                    0 -> { p.style = Paint.Style.FILL; c.drawCircle(cx, cy, size.toFloat(), p) }
                    1 -> { c.drawLine(cx - size, cy, cx + size, cy, p); c.drawLine(cx, cy - size, cx, cy + size, p) }
                    else -> c.drawCircle(cx, cy, size.toFloat(), p)
                }
            }
        }
        val box = size * 4 + 10
        val lp = WindowManager.LayoutParams(box, box, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.CENTER }
        wm.addView(v, lp); view = v
    }
    fun detach(wm: WindowManager) { view?.let { try { wm.removeView(it) } catch (_: Exception) {} }; view = null }
}
