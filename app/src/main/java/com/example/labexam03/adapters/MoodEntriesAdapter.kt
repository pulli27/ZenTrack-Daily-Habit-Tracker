// MoodEntriesAdapter.kt - RecyclerView Adapter for Mood Entries
package com.example.labexam03.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.model.MoodEntry
import com.example.labexam03.utils.DateUtils
import java.text.SimpleDateFormat
import java.util.*

class MoodEntriesAdapter(
    private val entries: MutableList<MoodEntry>,
    private val onEdit: (position: Int, entry: MoodEntry) -> Unit,
    private val onDelete: (position: Int, entry: MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodEntriesAdapter.MoodEntryViewHolder>() {

    class MoodEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView as CardView
        val tvMoodEmoji: TextView = itemView.findViewById(R.id.tvMoodEmoji)
        val tvMoodDate: TextView = itemView.findViewById(R.id.tvMoodDate)
        val tvMoodTime: TextView = itemView.findViewById(R.id.tvMoodTime)
        val tvMoodNote: TextView = itemView.findViewById(R.id.tvMoodNote)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditMood)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteMood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_entry, parent, false)
        return MoodEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodEntryViewHolder, position: Int) {
        val entry = entries[position]

        holder.tvMoodEmoji.text = entry.emoji
        holder.tvMoodTime.text = entry.timestamp
        holder.tvMoodNote.text = if (entry.note.isNotEmpty()) entry.note else "No notes added"

        // Format date label
        holder.tvMoodDate.text = when (entry.date) {
            DateUtils.getCurrentDate() -> "Today"
            getYesterdayDate() -> "Yesterday"
            else -> formatDisplayDate(entry.date)
        }

        // Optional subtle styling when note is empty
        if (entry.note.isEmpty()) {
            holder.tvMoodNote.alpha = 0.6f
            holder.tvMoodNote.textSize = 12f
        } else {
            holder.tvMoodNote.alpha = 1.0f
            holder.tvMoodNote.textSize = 14f
        }

        holder.btnEdit.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) onEdit(pos, entries[pos])
        }
        holder.btnDelete.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) onDelete(pos, entries[pos])
        }
    }

    override fun getItemCount() = entries.size

    /** Mutators to keep list + UI in sync */
    fun removeAt(position: Int) {
        if (position in entries.indices) {
            entries.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun updateAt(position: Int, updated: MoodEntry) {
        if (position in entries.indices) {
            entries[position] = updated
            notifyItemChanged(position)
        }
    }

    fun addAtTop(entry: MoodEntry) {
        entries.add(0, entry)
        notifyItemInserted(0)
    }

    private fun getYesterdayDate(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    private fun formatDisplayDate(dateString: String): String {
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outFmt = SimpleDateFormat("MMMM d", Locale.getDefault())
            val date = inFmt.parse(dateString)
            outFmt.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }
}
