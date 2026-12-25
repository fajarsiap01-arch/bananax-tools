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
    fun run(cmd: String): String {
        if (!isReady()) return ""
        return try {
            val p = Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
            p.inputStream.bufferedReader().readText()
        } catch (_: Throwable) { "" }
    }
}
