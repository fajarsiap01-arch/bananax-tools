package com.bananax.tools
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.*
import androidx.core.app.NotificationCompat
import rikka.shizuku.Shizuku
class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var sidebar: SidebarView? = null
    private var crosshair: CrosshairModule? = null
    private var fps: FpsModule? = null
    private var sensi: SensiModule? = null
    private var headlock: HeadlockModule? = null
    private var recoil: RecoilModule? = null
    private var boost: BoostModule? = null
    private var dnd: DndModule? = null
    private var pendingLaunchPkg: String? = null
    private val permListener = Shizuku.OnRequestPermissionResultListener { _, grant -> if (grant == 0) applyPending() }
    override fun onBind(i: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        sensi = SensiModule(this); headlock = HeadlockModule(this); recoil = RecoilModule(this); boost = BoostModule(this); dnd = DndModule(this)
        BypassModule.prepare()
        Shizuku.addRequestPermissionResultListener(permListener)
        startForeground(1, buildNotif())
        attachSidebar()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            pendingLaunchPkg = it.getStringExtra("pkg")
            if (it.getStringExtra("mode") == "competitive") {
                boost?.lockRhz()
                if (ShizukuBridge.isReady()) applyPending()
            }
        }
        return START_STICKY
    }
    private fun applyPending() {
        pendingLaunchPkg?.let { pkg ->
            packageManager.getLaunchIntentForPackage(pkg)?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(this) }
            pendingLaunchPkg = null
        }
    }
    private fun buildNotif(): Notification {
        val ch = NotificationChannel("bx", "BananaX", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "bx").setContentTitle("BananaX aktif").setContentText("Sidebar siap").setSmallIcon(android.R.drawable.ic_menu_manage).build()
    }
    private fun attachSidebar() {
        if (!Settings.canDrawOverlays(this)) return
        val p = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.END or Gravity.CENTER_VERTICAL }
        sidebar = SidebarView(this, wm, p, object : SidebarView.Callback {
            override fun onSensi(x: Int, y: Int, accel: Int, area: Int, on: Boolean) { sensi?.setX(x); sensi?.setY(y); sensi?.setAccel(accel); sensi?.setArea(area); sensi?.toggle(on) }
            override fun onCrosshair(model: Int, size: Int, opacity: Int, color: Int, on: Boolean) {
                if (on) { crosshair = crosshair ?: CrosshairModule(this@OverlayService); crosshair?.attach(wm, model, size, color, opacity) } else crosshair?.detach(wm)
            }
            override fun onHeadlock(level: Int, on: Boolean) { headlock?.setLevel(level); headlock?.enable(wm, on) }
            override fun onFps(on: Boolean) { if (on) { fps = fps ?: FpsModule(this@OverlayService); fps?.attach(wm) } else fps?.detach(wm) }
            override fun onBoost() { boost?.lockRhz() }
            override fun onDnd(on: Boolean) { if (on) dnd?.enable() else dnd?.disable() }
            override fun onRecoil(on: Boolean) { recoil?.enable(on) }
            override fun onCloseAll() { closeAll() }
        })
        wm.addView(sidebar, p)
    }
    private fun closeAll() {
        crosshair?.detach(wm); crosshair = null; fps?.detach(wm); fps = null; headlock?.enable(wm, false); sensi?.toggle(false); dnd?.disable(); recoil?.enable(false); boost?.unlock(); BypassModule.cleanup(); stopSelf()
    }
    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permListener)
        sidebar?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        super.onDestroy()
    }
}
