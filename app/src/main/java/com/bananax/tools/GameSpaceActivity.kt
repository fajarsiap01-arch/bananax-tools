package com.bananax.tools
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
class GameSpaceActivity : AppCompatActivity() {
    private val games = mutableListOf<Game>()
    private lateinit var adapter: GameAdapter
    private val REQ_PICK = 2001
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_game_space)
        val rv = findViewById<RecyclerView>(R.id.rvGames)
        adapter = GameAdapter(games) { g -> showModeDialog(g) }
        rv.layoutManager = LinearLayoutManager(this); rv.adapter = adapter; load()
        findViewById<Button>(R.id.btnAddGame).setOnClickListener {
            val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER); startActivityForResult(i, REQ_PICK)
        }
    }
    private fun showModeDialog(g: Game) {
        AlertDialog.Builder(this).setTitle(g.name)
            .setItems(arrayOf("Mode 1 Normal Launch", "Mode 2 Competitive")) { _, w -> if (w == 0) launchNormal(g) else launchCompetitive(g) }.show()
    }
    private fun launchNormal(g: Game) {
        packageManager.getLaunchIntentForPackage(g.pkg)?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(this) }
    }
    private fun launchCompetitive(g: Game) {
        playRocketAnim {
            val overlay = Intent(this, OverlayService::class.java).apply { putExtra("mode", "competitive"); putExtra("pkg", g.pkg) }
            startForegroundService(overlay)
            if (ShizukuBridge.isReady()) packageManager.getLaunchIntentForPackage(g.pkg)?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(this) }
        }
    }
    private fun playRocketAnim(then: () -> Unit) {
        val root = FrameLayout(this); root.addView(RocketAnimView(this), FrameLayout.LayoutParams(-1, -1)); setContentView(root); root.postDelayed({ then() }, 1800)
    }
    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req == REQ_PICK && data != null) {
            val pkg = data.`package` ?: data.component?.packageName ?: return
            val app = packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
            games.add(Game(app, pkg)); adapter.notifyItemInserted(games.size - 1); save()
        }
    }
    private fun save() {
        val arr = JSONArray(); games.forEach { arr.put(org.json.JSONObject().put("n", it.name).put("p", it.pkg)) }
        getSharedPreferences("bx_games", MODE_PRIVATE).edit().putString("g", arr.toString()).apply()
    }
    private fun load() {
        val arr = JSONArray(getSharedPreferences("bx_games", MODE_PRIVATE).getString("g", "[]")!!)
        for (i in 0 until arr.length()) { val o = arr.getJSONObject(i); games.add(Game(o.getString("n"), o.getString("p"))) }
    }
}
