package com.bananax.tools
import android.content.Context
class BoostModule(private val ctx: Context) {
    fun lockRhz() {
        ShizukuBridge.run("cmd power set-fixed-performance-mode-enabled true")
        ShizukuBridge.run("settings put global window_animation_scale 0.5")
        ShizukuBridge.run("settings put global transition_animation_scale 0.5")
        ShizukuBridge.run("settings put global animator_duration_scale 0.5")
    }
    fun unlock() {
        ShizukuBridge.run("cmd power set-fixed-performance-mode-enabled false")
        ShizukuBridge.run("settings put global window_animation_scale 1.0")
        ShizukuBridge.run("settings put global transition_animation_scale 1.0")
        ShizukuBridge.run("settings put global animator_duration_scale 1.0")
    }
}
