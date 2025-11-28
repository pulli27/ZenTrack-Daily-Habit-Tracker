package com.example.labexam03.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.model.Habit

class HabitsAdapter(
    private val habits: MutableList<Habit>,
    private val onHabitCheck: (Habit, Boolean) -> Unit,
    private val onEditHabit: (position: Int, habit: Habit) -> Unit,
    private val onDeleteHabit: (position: Int, habit: Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView as CardView
        val ivCheck: ImageView = itemView.findViewById(R.id.ivCheck)
        val tvHabitIcon: TextView = itemView.findViewById(R.id.tvHabitIcon)
        val tvHabitTitle: TextView = itemView.findViewById(R.id.tvHabitTitle)
        val tvHabitDescription: TextView = itemView.findViewById(R.id.tvHabitDescription)
        val tvHabitStreak: TextView = itemView.findViewById(R.id.tvHabitStreak)
        val tvHabitTime: TextView = itemView.findViewById(R.id.tvHabitTime)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(v)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]

        holder.tvHabitIcon.text = habit.icon
        holder.tvHabitTitle.text = habit.name
        holder.tvHabitDescription.text = habit.description
        holder.tvHabitStreak.text = "🔥 ${habit.streak} day streak"

        // Real time from SharedPreferences
        val ctx = holder.itemView.context
        val sp = ctx.getSharedPreferences("ZenTrackPrefs", android.content.Context.MODE_PRIVATE)
        val timeStr = sp.getString("habit_time_${habit.id}", null)
        holder.tvHabitTime.text = timeStr ?: "—"

        // Only flip the check icon; no card recolor
        holder.ivCheck.isSelected = habit.isCompleted
        holder.ivCheck.setOnClickListener {
            val newState = !habit.isCompleted
            habit.isCompleted = newState
            holder.ivCheck.isSelected = newState
            onHabitCheck(habit, newState)
        }

        holder.btnEdit.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) onEditHabit(pos, habits[pos])
        }
        holder.btnDelete.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) onDeleteHabit(pos, habits[pos])
        }

        val iconBg = when (habit.name.lowercase()) {
            "drink 8 glasses of water" -> R.drawable.habit_icon_water
            "exercise for 30 minutes" -> R.drawable.habit_icon_exercise
            "meditate for 10 minutes" -> R.drawable.habit_icon_meditation
            "read for 20 minutes" -> R.drawable.habit_icon_read
            "take daily vitamins" -> R.drawable.habit_icon_vitamins
            "get 8 hours of sleep" -> R.drawable.habit_icon_sleep
            else -> R.drawable.habit_icon_default
        }
        holder.tvHabitIcon.setBackgroundResource(iconBg)
    }

    override fun getItemCount(): Int = habits.size

    fun removeAt(position: Int) {
        if (position in habits.indices) {
            habits.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun updateAt(position: Int, updated: Habit) {
        if (position in habits.indices) {
            habits[position] = updated
            notifyItemChanged(position)
        }
    }

    fun add(h: Habit) {
        habits.add(h)
        notifyItemInserted(habits.lastIndex)
    }
}
