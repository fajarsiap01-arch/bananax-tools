package com.bananax.tools

import android.app.NotificationManager
import android.content.Context

class DndModule(private val ctx: Context) {
    private val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private var previous: Int? = null

    fun enable() {
        if (previous != null || !manager.isNotificationPolicyAccessGranted) return
        try {
            val filter = manager.currentInterruptionFilter
            manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            previous = filter
        } catch (_: SecurityException) { }
    }

    fun disable() {
        val filter = previous ?: return
        try {
            manager.setInterruptionFilter(filter)
            previous = null
        } catch (_: SecurityException) { }
    }
}
