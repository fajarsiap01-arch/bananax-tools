package com.bananax.tools

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val prefs by lazy { getSharedPreferences("bx", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val key = findViewById<EditText>(R.id.etKey)
        findViewById<Button>(R.id.btnShizuku).setOnClickListener {
            ShizukuBridge.request(this)
        }
        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            if (Settings.canDrawOverlays(this)) {
                toast("Izin overlay sudah aktif")
            } else {
                try {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } catch (_: Exception) {
                    toast("Pengaturan overlay tidak tersedia")
                }
            }
        }
        findViewById<Button>(R.id.btnUnlock).setOnClickListener {
            if (KeyGate.verify(key.text.toString().trim(), this)) {
                prefs.edit().putBoolean("unlocked", true).apply()
                key.text.clear()
                toast("Akses terbuka")
            } else {
                key.error = "Key salah"
            }
        }
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            when {
                !prefs.getBoolean("unlocked", false) -> toast("Buka akses terlebih dahulu")
                !Settings.canDrawOverlays(this) -> toast("Izinkan overlay terlebih dahulu")
                else -> {
                    try {
                        startForegroundService(Intent(this, OverlayService::class.java))
                        toast("Permintaan mulai dikirim")
                    } catch (_: Exception) {
                        toast("Layanan gagal dimulai")
                    }
                }
            }
        }
        findViewById<Button>(R.id.btnGameSpace).setOnClickListener {
            startActivity(Intent(this, GameSpaceActivity::class.java))
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
