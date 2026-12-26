package com.bananax.tools

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView

class GameAdapter(
    private val data: List<Game>,
    private val onClick: (Game) -> Unit,
    private val onRemove: (Game) -> Unit
) : RecyclerView.Adapter<GameAdapter.VH>() {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvGameName)
        val pkg: TextView = v.findViewById(R.id.tvGamePkg)
        val icon: ImageView = v.findViewById(R.id.ivGameIcon)
        val remove: Button = v.findViewById(R.id.btnRemoveGame)
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_game, p, false))
    override fun onBindViewHolder(h: VH, pos: Int) {
        val g = data[pos]
        h.name.text = g.name
        h.pkg.text = g.pkg
        try { h.icon.setImageDrawable(h.itemView.context.packageManager.getApplicationIcon(g.pkg)) }
        catch (_: Exception) { h.icon.setImageResource(android.R.drawable.sym_def_app_icon) }
        h.itemView.setOnClickListener { onClick(g) }
        h.remove.setOnClickListener { onRemove(g) }
    }
    override fun getItemCount() = data.size
}
