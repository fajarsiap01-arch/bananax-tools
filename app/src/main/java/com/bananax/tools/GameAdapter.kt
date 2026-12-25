package com.bananax.tools
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
class GameAdapter(private val data: List<Game>, private val onClick: (Game) -> Unit) : RecyclerView.Adapter<GameAdapter.VH>() {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvGameName)
        val pkg: TextView = v.findViewById(R.id.tvGamePkg)
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(LayoutInflater.from(p.context).inflate(R.layout.item_game, p, false))
    override fun onBindViewHolder(h: VH, pos: Int) {
        val g = data[pos]; h.name.text = g.name; h.pkg.text = g.pkg; h.itemView.setOnClickListener { onClick(g) }
    }
    override fun getItemCount() = data.size
}
