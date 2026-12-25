package com.bananax.tools
import android.app.NotificationManager
import android.content.Context
class DndModule(private val ctx: Context) {
    fun enable() {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try { nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY) } catch (_: Exception) {}
        ShizukuBridge.run("cmd notification set_dnd on")
    }
    fun disable() {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try { nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL) } catch (_: Exception) {}
        ShizukuBridge.run("cmd notification set_dnd off")
    }
}
