package com.bananax.tools
import android.content.Context
class SensiModule(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("bx_sensi", Context.MODE_PRIVATE)
    fun setX(v: Int) { prefs.edit().putInt("x", v.coerceIn(1, 15)).apply(); flush() }
    fun setY(v: Int) { prefs.edit().putInt("y", v.coerceIn(1, 15)).apply(); flush() }
    fun setAccel(v: Int) { prefs.edit().putInt("a", v.coerceIn(1, 15)).apply(); flush() }
    fun setArea(i: Int) { prefs.edit().putInt("area", i).apply(); flush() }
    fun toggle(on: Boolean) { prefs.edit().putBoolean("on", on).apply(); flush() }
    private fun flush() {
        val x = prefs.getInt("x", 10); val y = prefs.getInt("y", 10)
        val a = prefs.getInt("a", 8); val area = prefs.getInt("area", 1)
        val on = prefs.getBoolean("on", true)
        ShizukuBridge.run("echo x=$x y=$y a=$a area=$area on=$on > /data/local/tmp/bananax_sensi.cfg")
        ShizukuBridge.run("settings put secure pointer_speed ${(if (on) x else 10).coerceIn(1, 15)}")
        ShizukuBridge.run("settings put secure touch_slop_scale ${a.coerceIn(1, 15)}")
    }
}
