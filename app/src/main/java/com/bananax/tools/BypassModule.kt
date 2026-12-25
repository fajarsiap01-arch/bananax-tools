package com.bananax.tools
object BypassModule {
    fun prepare() { ShizukuBridge.run("settings put secure bananax_mode overlay") }
    fun cleanup() {
        ShizukuBridge.run("rm -f /data/local/tmp/bananax_*.cfg")
        ShizukuBridge.run("settings delete secure bananax_mode")
        ShizukuBridge.run("settings delete secure bananax_recoil")
        ShizukuBridge.run("settings delete secure bananax_spread")
        ShizukuBridge.run("settings put secure pointer_speed 0")
    }
}
