package com.bananax.tools
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.View
import android.view.animation.LinearInterpolator
class RocketAnimView(ctx: Context) : View(ctx) {
    private var progress = 0f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    init {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800; interpolator = LinearInterpolator()
            addUpdateListener { progress = it.animatedValue as Float; invalidate() }
            start()
        }
    }
    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val g = LinearGradient(0f, 0f, 0f, h, Color.parseColor("#FFD400"), Color.parseColor("#0A0A0A"), Shader.TileMode.CLAMP)
        paint.shader = g; c.drawRect(0f, 0f, w, h, paint)
        val y = h - (h * progress * 1.1f); val cx = w / 2f
        paint.shader = null; paint.color = Color.parseColor("#0A0A0A")
        c.drawRoundRect(cx - 40, y - 120, cx + 40, y, 30f, 30f, paint)
        c.drawCircle(cx, y - 130, 30f, paint)
        paint.color = Color.parseColor("#FFD400")
        c.drawRoundRect(cx - 15, y, cx + 15, y + 70 * progress, 8f, 8f, paint)
        paint.color = Color.WHITE; c.drawCircle(cx, y - 60, 12f, paint)
    }
}
