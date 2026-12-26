package com.bananax.tools

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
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
    private lateinit var empty: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_space)
        load()
        empty = findViewById(R.id.emptyGames)
        adapter = GameAdapter(games, { launch(it) }, { remove(it) })
        findViewById<RecyclerView>(R.id.rvGames).apply {
            layoutManager = LinearLayoutManager(this@GameSpaceActivity)
            adapter = this@GameSpaceActivity.adapter
        }
        updateEmpty()
        findViewById<Button>(R.id.btnAddGame).setOnClickListener { pickGame() }
        findViewById<Button>(R.id.btnGraphics).setOnClickListener { graphicsHelp() }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun updateEmpty() { empty.visibility = if (games.isEmpty()) View.VISIBLE else View.GONE }

    private fun pickGame() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent, 0)
            .map { Game(it.loadLabel(packageManager).toString(), it.activityInfo.packageName) }
            .filter { it.pkg != packageName && games.none { g -> g.pkg == it.pkg } }
            .distinctBy { it.pkg }.sortedBy { it.name.lowercase() }
        if (apps.isEmpty()) {
            Toast.makeText(this, "Tidak ada aplikasi lain untuk ditambahkan", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Pilih aplikasi")
            .setItems(apps.map { it.name }.toTypedArray()) { _, index ->
                games.add(apps[index])
                adapter.notifyItemInserted(games.lastIndex)
                save()
                updateEmpty()
            }.setNegativeButton("Batal", null).show()
    }

    private fun remove(game: Game) {
        AlertDialog.Builder(this).setTitle("Hapus dari Game Space?")
            .setMessage(game.name + " tidak akan dihapus dari HP.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                val index = games.indexOf(game)
                if (index >= 0) {
                    games.removeAt(index)
                    adapter.notifyItemRemoved(index)
                    save()
                    updateEmpty()
                }
            }.show()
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

    private fun graphicsHelp() {
        AlertDialog.Builder(this).setTitle("Grafik / ANGLE")
            .setMessage("ANGLE adalah pilihan driver grafis Android jika didukung perangkat. Ini tidak mengubah tekstur FF secara langsung dan belum tentu lebih ringan. Untuk mengurangi beban, pilih grafis Smooth di pengaturan FF. Opsi driver dapat diperiksa di Opsi pengembang bila tersedia.")
            .setNegativeButton("Tutup", null)
            .setPositiveButton("Opsi pengembang") { _, _ ->
                try { startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
                catch (_: Exception) { Toast.makeText(this, "Opsi pengembang tidak tersedia", Toast.LENGTH_SHORT).show() }
            }.show()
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
            if (pkg.isNotBlank() && name.isNotBlank() && games.none { it.pkg == pkg }) games.add(Game(name, pkg))
        }
    }
}
