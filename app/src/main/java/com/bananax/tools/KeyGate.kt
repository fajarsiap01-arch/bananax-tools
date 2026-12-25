package com.bananax.tools
import android.content.Context
import android.content.pm.PackageManager
import java.security.MessageDigest
object KeyGate {
    private val K = intArrayOf(0x50, 0x72, 0x61, 0x62, 0x6F, 0x77, 0x6F)
    fun expected(): String = buildString { for (i in K.indices) append(K[i].toChar()) }
    fun verify(input: String, ctx: Context): Boolean {
        return sha256(input).contentEquals(sha256(expected()))
    }
    private fun sha256(s: String): ByteArray = MessageDigest.getInstance("SHA-256").digest(s.toByteArray())
}
