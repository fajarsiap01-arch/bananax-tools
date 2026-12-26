package com.bananax.tools
import android.content.Context
import android.graphics.Color
import android.view.*
import android.widget.*
import androidx.appcompat.widget.SwitchCompat
class SidebarView(ctx: Context, private val wm: WindowManager, private val lp: WindowManager.LayoutParams, private val cb: Callback) : FrameLayout(ctx) {
    interface Callback {
        fun onSensi(x: Int, y: Int, accel: Int, area: Int, on: Boolean)
        fun onCrosshair(model: Int, size: Int, opacity: Int, color: Int, on: Boolean)
        fun onHeadlock(level: Int, on: Boolean)
        fun onFps(on: Boolean)
        fun onBoost()
        fun onDnd(on: Boolean)
        fun onRecoil(on: Boolean)
        fun onCloseAll()
    }
    private var expanded = false
    private val panel = LinearLayout(ctx)
    private val handle = TextView(ctx)
    private var sx = 10; private var sy = 10; private var sa = 8; private var sarea = 1; private var sOn = true
    private var cmodel = 0; private var csize = 4; private var cop = 80; private var ccolor = 0; private var cOn = false
    private var hl = 0
    init {
        handle.apply { text = "🍌"; textSize = 20f; setTextColor(Color.parseColor("#0A0A0A")); setBackgroundColor(Color.parseColor("#FFD400")); setPadding(24, 24, 24, 24); setOnClickListener { toggle() } }
        panel.apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#0A0A0A")); setPadding(28, 28, 28, 28); visibility = View.GONE }
        val column = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(ctx).apply {
            addView(panel)
            visibility = View.GONE
        }
        handle.setOnClickListener {
            expanded = !expanded
            panel.visibility = if (expanded) View.VISIBLE else View.GONE
            scroll.visibility = if (expanded) View.VISIBLE else View.GONE
        }
        buildMenu()
        column.addView(handle)
        column.addView(scroll, LinearLayout.LayoutParams(
            (280 * resources.displayMetrics.density).toInt(),
            (resources.displayMetrics.heightPixels * 0.65f).toInt()
        ))
        addView(column)
    }
    private fun toggle() { expanded = !expanded; panel.visibility = if (expanded) View.VISIBLE else View.GONE }
    private fun pushSensi() = cb.onSensi(sx, sy, sa, sarea, sOn)
    private fun crossColor(): Int = when (ccolor) { 0 -> Color.YELLOW; 1 -> Color.BLACK; else -> Color.WHITE }
    private fun pushCross() = cb.onCrosshair(cmodel, csize, cop, crossColor(), cOn)
    private fun buildMenu() {
        panel.addView(title("Sensitivity"))
        panel.addView(SwitchCompat(ctx).apply { text = "Aktifkan"; setTextColor(Color.WHITE); isChecked = sOn; setOnCheckedChangeListener { _, v -> sOn = v; pushSensi() } })
        panel.addView(slider("Sensi X", 1..15, sx) { sx = it; pushSensi() })
        panel.addView(slider("Sensi Y", 1..15, sy) { sy = it; pushSensi() })
        panel.addView(slider("Akselerasi", 1..15, sa) { sa = it; pushSensi() })
        panel.addView(segmented("Area", listOf("Kiri", "Semua", "Kanan"), sarea) { sarea = it; pushSensi() })
        panel.addView(title("Crosshair"))
        panel.addView(SwitchCompat(ctx).apply { text = "Aktifkan"; setTextColor(Color.WHITE); isChecked = cOn; setOnCheckedChangeListener { _, v -> cOn = v; pushCross() } })
        panel.addView(segmented("Model", listOf("Dot", "Plus", "Circle"), cmodel) { cmodel = it; pushCross() })
        panel.addView(slider("Ukuran", 1..10, csize) { csize = it; pushCross() })
        panel.addView(slider("Opacity", 10..100, cop) { cop = it; pushCross() })
        panel.addView(segmented("Warna", listOf("Kuning", "Hitam", "Putih"), ccolor) { ccolor = it; pushCross() })
        panel.addView(title("Headlock"))
        panel.addView(SwitchCompat(ctx).apply { text = "Aktifkan"; setTextColor(Color.WHITE); setOnCheckedChangeListener { _, v -> cb.onHeadlock(hl, v) } })
        panel.addView(segmented("Level", listOf("3%", "6%", "12%"), 0) { hl = it; cb.onHeadlock(it, true) })
        panel.addView(title("Show FPS"))
        panel.addView(SwitchCompat(ctx).apply { text = "Aktifkan FPS"; setTextColor(Color.WHITE); setOnCheckedChangeListener { _, v -> cb.onFps(v) } })
        panel.addView(title("Performance"))
        panel.addView(button("Screen Smoother + Lock RHZ") { cb.onBoost() })
        panel.addView(SwitchCompat(ctx).apply { text = "Jangan Ganggu"; setTextColor(Color.WHITE); setOnCheckedChangeListener { _, v -> cb.onDnd(v) } })
        panel.addView(SwitchCompat(ctx).apply { text = "Low Recoil 4%"; setTextColor(Color.WHITE); setOnCheckedChangeListener { _, v -> cb.onRecoil(v) } })
        panel.addView(button("Tutup Menu & Matikan Semua") { cb.onCloseAll() })
        panel.addView(TextView(ctx).apply { text = "Made by jarot"; setTextColor(Color.parseColor("#FFD400")); textSize = 11f; setPadding(0, 24, 0, 0) })
    }
    private fun title(t: String) = TextView(ctx).apply { text = t; setTextColor(Color.parseColor("#FFD400")); textSize = 14f; setPadding(0, 20, 0, 8) }
    private fun button(t: String, f: () -> Unit) = Button(ctx).apply { text = t; setBackgroundColor(Color.parseColor("#1A1A1A")); setTextColor(Color.parseColor("#FFD400")); setOnClickListener { f() } }
    private fun slider(label: String, range: IntRange, init: Int, f: (Int) -> Unit) = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        val tv = TextView(ctx).apply { text = "$label: $init"; setTextColor(Color.WHITE); width = 220 }
        val sb = SeekBar(ctx).apply { max = range.last - range.first; progress = init - range.first }
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) { val v = p + range.first; tv.text = "$label: $v"; f(v) }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        addView(tv); addView(sb)
    }
    private fun segmented(label: String, opts: List<String>, init: Int, f: (Int) -> Unit) = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        addView(TextView(ctx).apply { text = label; setTextColor(Color.WHITE) })
        val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        opts.forEachIndexed { i, o ->
            row.addView(Button(ctx).apply {
                text = o
                setBackgroundColor(if (i == init) Color.parseColor("#FFD400") else Color.parseColor("#1A1A1A"))
                setTextColor(if (i == init) Color.parseColor("#0A0A0A") else Color.parseColor("#FFD400"))
                setOnClickListener { f(i) }
            })
        }
        addView(row)
    }
}
