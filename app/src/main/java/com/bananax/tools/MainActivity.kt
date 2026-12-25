package com.bananax.tools
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_main)
        val keyEt = findViewById<EditText>(R.id.etKey)
        findViewById<Button>(R.id.btnShizuku).setOnClickListener { ShizukuBridge.request(this); Toast.makeText(this, "Shizuku requested", Toast.LENGTH_SHORT).show() }
        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        findViewById<Button>(R.id.btnUnlock).setOnClickListener {
            if (KeyGate.verify(keyEt.text.toString().trim(), this)) {
                getSharedPreferences("bx", MODE_PRIVATE).edit().putBoolean("unlocked", true).apply()
                Toast.makeText(this, "Unlocked", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this, "Key salah", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            if (!getSharedPreferences("bx", MODE_PRIVATE).getBoolean("unlocked", false)) { Toast.makeText(this, "Unlock dulu", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            startForegroundService(Intent(this, OverlayService::class.java))
            Toast.makeText(this, "BananaX aktif", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnGameSpace).setOnClickListener { startActivity(Intent(this, GameSpaceActivity::class.java)) }
    }
}
