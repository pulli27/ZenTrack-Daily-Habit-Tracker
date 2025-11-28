package com.example.labexam03.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.model.WaterIntake

class WaterIntakeAdapter(
    private val intakeList: List<WaterIntake>,
    private val onDeleteClick: (WaterIntake) -> Unit
) : RecyclerView.Adapter<WaterIntakeAdapter.WaterIntakeViewHolder>() {

    class WaterIntakeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIntakeAmount: TextView = itemView.findViewById(R.id.tvIntakeAmount)
        val tvIntakeTime: TextView = itemView.findViewById(R.id.tvIntakeTime)
        val btnDeleteIntake: ImageButton = itemView.findViewById(R.id.btnDeleteIntake)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WaterIntakeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_water_intake, parent, false)
        return WaterIntakeViewHolder(view)
    }

    override fun onBindViewHolder(holder: WaterIntakeViewHolder, position: Int) {
        val intake = intakeList[position]

        // Format amount text
        val amountText = if (intake.amount == 1.0f) {
            "1 glass of water"
        } else {
            "${intake.amount.toInt()} glasses of water"
        }

        holder.tvIntakeAmount.text = amountText
        holder.tvIntakeTime.text = intake.timestamp

        holder.btnDeleteIntake.setOnClickListener {
            onDeleteClick(intake)
        }
    }

    override fun getItemCount() = intakeList.size
}