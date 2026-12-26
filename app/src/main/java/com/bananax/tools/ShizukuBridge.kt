package com.bananax.tools
import rikka.shizuku.Shizuku
object ShizukuBridge {
    private const val REQ = 1001
    fun isReady(): Boolean = try { Shizuku.pingBinder() && Shizuku.checkSelfPermission() == 0 } catch (_: Throwable) { false }
    fun request(activity: android.app.Activity?) {
        if (!Shizuku.pingBinder()) return
        if (Shizuku.isPreV11()) { Shizuku.requestPermission(REQ); return }
        if (Shizuku.checkSelfPermission() != 0) Shizuku.requestPermission(REQ)
    }
    // Shell execution is unavailable through the public Shizuku API.
    // Keep unsupported controls inactive rather than claiming success.
    fun run(cmd: String): String = ""
}
