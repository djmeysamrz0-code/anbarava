package com.example.inventory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.inventory.model.InventoryItem

class InventoryAdapter(var items: MutableList<InventoryItem>) : RecyclerView.Adapter<InventoryAdapter.VH>() {
    inner class VH(view: View): RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvSku: TextView = view.findViewById(R.id.tvSku)
        val tvCount: TextView = view.findViewById(R.id.tvCount)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_row, parent, false)
        return VH(v)
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val it = items[position]
        holder.tvName.text = it.name
        holder.tvSku.text = it.sku
        holder.tvCount.text = it.count.toString()
    }
    override fun getItemCount(): Int = items.size
    fun updateList(newList: List<InventoryItem>) {
        items.clear(); items.addAll(newList); notifyDataSetChanged()
    }
}
