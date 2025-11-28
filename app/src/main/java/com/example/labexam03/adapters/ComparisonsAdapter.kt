package com.example.labexam03.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.model.WeekComparison

class ComparisonsAdapter(private val items: List<WeekComparison>) :
    RecyclerView.Adapter<ComparisonsAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(android.R.id.text1)
        val value: TextView = itemView.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val prefix = if (item.change > 0f) "+" else ""
        holder.title.text = item.title
        holder.value.text = "$prefix${trim(item.change)}${item.unit}"
        holder.value.setTextColor(
            when {
                item.change > 0f -> Color.parseColor("#27AE60") // positive
                item.change < 0f -> Color.parseColor("#E74C3C") // negative
                else -> Color.parseColor("#666666")
            }
        )
    }

    private fun trim(v: Float): String =
        if (v % 1f == 0f) v.toInt().toString() else String.format("%.1f", v)

    override fun getItemCount(): Int = items.size
}
