package com.bananax.tools
import android.content.Context
class RecoilModule(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("bx_recoil", Context.MODE_PRIVATE)
    fun enable(on: Boolean) {
        prefs.edit().putBoolean("on", on).apply()
        if (on) {
            ShizukuBridge.run("settings put secure bananax_recoil 4")
            ShizukuBridge.run("settings put secure bananax_spread 4")
            ShizukuBridge.run("echo recoil=4 spread=4 > /data/local/tmp/bananax_recoil.cfg")
        } else {
            ShizukuBridge.run("settings delete secure bananax_recoil")
            ShizukuBridge.run("settings delete secure bananax_spread")
        }
    }
}
