package com.bananax.tools

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject

class GameSpaceActivity : AppCompatActivity() {
    private val games = mutableListOf<Game>()
    private lateinit var adapter: GameAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_space)
        load()
        adapter = GameAdapter(games) { launch(it) }
        findViewById<RecyclerView>(R.id.rvGames).apply {
            layoutManager = LinearLayoutManager(this@GameSpaceActivity)
            adapter = this@GameSpaceActivity.adapter
        }
        findViewById<Button>(R.id.btnAddGame).setOnClickListener { pickGame() }
    }

    private fun pickGame() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent, 0)
            .map { Game(it.loadLabel(packageManager).toString(), it.activityInfo.packageName) }
            .filter { it.pkg != packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.name.lowercase() }
        if (apps.isEmpty()) {
            Toast.makeText(this, "Tidak ada aplikasi tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this).setTitle("Tambah aplikasi")
            .setItems(apps.map { it.name }.toTypedArray()) { _, index ->
                val game = apps[index]
                if (games.none { it.pkg == game.pkg }) {
                    games.add(game)
                    adapter.notifyItemInserted(games.lastIndex)
                    save()
                }
            }.setNegativeButton("Batal", null).show()
    }

    private fun launch(game: Game) {
        val intent = packageManager.getLaunchIntentForPackage(game.pkg)
        if (intent == null) {
            Toast.makeText(this, "Aplikasi tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        try { startActivity(intent) }
        catch (_: Exception) { Toast.makeText(this, "Gagal membuka aplikasi", Toast.LENGTH_SHORT).show() }
    }

    private fun save() {
        val arr = JSONArray()
        games.forEach { arr.put(JSONObject().put("n", it.name).put("p", it.pkg)) }
        getSharedPreferences("bx_games", MODE_PRIVATE).edit().putString("g", arr.toString()).apply()
    }

    private fun load() {
        val raw = getSharedPreferences("bx_games", MODE_PRIVATE).getString("g", "[]") ?: "[]"
        val arr = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val pkg = obj.optString("p")
            val name = obj.optString("n")
            if (pkg.isNotBlank() && name.isNotBlank()) games.add(Game(name, pkg))
        }
    }
}
