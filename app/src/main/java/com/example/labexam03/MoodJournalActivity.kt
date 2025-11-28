// MoodJournalActivity.kt
package com.example.labexam03

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.adapters.MoodEntriesAdapter
import com.example.labexam03.data.WellnessDataManager
import com.example.labexam03.model.MoodEntry
import com.example.labexam03.utils.DateUtils
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalActivity : AppCompatActivity() {

    private lateinit var dataManager: WellnessDataManager
    private lateinit var moodEntriesAdapter: MoodEntriesAdapter

    // UI Components
    private lateinit var btnBack: ImageButton
    private lateinit var etMoodNote: EditText
    private lateinit var btnSaveMood: Button
    private lateinit var rvMoodEntries: RecyclerView

    // Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHydration: LinearLayout
    private lateinit var navSettings: LinearLayout

    // Mood Selection
    private lateinit var moodTerrible: TextView
    private lateinit var moodBad: TextView
    private lateinit var moodNeutral: TextView
    private lateinit var moodGood: TextView
    private lateinit var moodAmazing: TextView

    private val moodOptions = mutableListOf<TextView>()
    private var selectedMood = "😐"
    private var selectedMoodLevel = 3

    private val moodEntries = mutableListOf<MoodEntry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mood_journal)

        dataManager = WellnessDataManager(this)

        initViews()
        setupMoodSelector()
        setupRecyclerView()
        loadMoodEntries()
        setupClickListeners()
        setupNavigation()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        etMoodNote = findViewById(R.id.etMoodNote)
        btnSaveMood = findViewById(R.id.btnSaveMood)
        rvMoodEntries = findViewById(R.id.rvMoodEntries)

        // Mood options
        moodTerrible = findViewById(R.id.moodTerrible)
        moodBad = findViewById(R.id.moodBad)
        moodNeutral = findViewById(R.id.moodNeutral)
        moodGood = findViewById(R.id.moodGood)
        moodAmazing = findViewById(R.id.moodAmazing)
        moodOptions.addAll(listOf(moodTerrible, moodBad, moodNeutral, moodGood, moodAmazing))

        // Navigation
        navHome = findViewById(R.id.navHome)
        navHabits = findViewById(R.id.navHabits)
        navMood = findViewById(R.id.navMood)
        navHydration = findViewById(R.id.navHydration)
        navSettings = findViewById(R.id.navSettings)
    }

    private fun setupMoodSelector() {
        val moodData = listOf(
            Triple("😢", 1, "terrible"),
            Triple("😕", 2, "bad"),
            Triple("😐", 3, "neutral"),
            Triple("😊", 4, "good"),
            Triple("😄", 5, "amazing")
        )
        moodOptions.forEachIndexed { index, textView ->
            val (emoji, level, _) = moodData[index]
            textView.setOnClickListener { selectMood(textView, emoji, level) }
        }
    }

    private fun selectMood(selectedView: TextView, emoji: String, level: Int) {
        // Reset all
        moodOptions.forEach { it.setBackgroundResource(R.drawable.mood_option_background) }
        // Highlight selected
        selectedView.setBackgroundResource(R.drawable.mood_option_selected)
        selectedMood = emoji
        selectedMoodLevel = level
    }

    private fun setupRecyclerView() {
        moodEntriesAdapter = MoodEntriesAdapter(
            entries = moodEntries,
            onEdit = { position, entry -> showEditEntryDialog(position, entry) },
            onDelete = { position, entry -> deleteEntry(position, entry) }
        )
        rvMoodEntries.apply {
            layoutManager = LinearLayoutManager(this@MoodJournalActivity)
            adapter = moodEntriesAdapter
        }
    }

    private fun loadMoodEntries() {
        // Read from storage; if empty, seed once.
        val stored = readMoodEntries()
        moodEntries.clear()
        if (stored.isNotEmpty()) {
            moodEntries.addAll(stored)
        } else {
            moodEntries.addAll(seedSampleEntries())
            saveMoodEntries() // persist the seed
        }
        moodEntriesAdapter.notifyDataSetChanged()

        // Update today's mood in data manager if exists
        moodEntries.find { it.date == DateUtils.getCurrentDate() }?.let {
            dataManager.setTodayMood(it.emoji)
        }
    }

    private fun seedSampleEntries(): List<MoodEntry> {
        return listOf(
            MoodEntry(
                id = 1,
                emoji = "😊",
                moodLevel = 4,
                note = "Had a great workout this morning and feeling energized! Looking forward to the weekend.",
                timestamp = "14:30",
                date = DateUtils.getCurrentDate()
            ),
            MoodEntry(
                id = 2,
                emoji = "😄",
                moodLevel = 5,
                note = "Amazing day! Completed all my habits and had dinner with friends. Feeling grateful.",
                timestamp = "19:45",
                date = getDateDaysAgo(1)
            ),
            MoodEntry(
                id = 3,
                emoji = "😐",
                moodLevel = 3,
                note = "Feeling neutral today. Work was busy but manageable. Need to remember to take breaks.",
                timestamp = "13:15",
                date = getDateDaysAgo(2)
            )
        )
    }

    private fun getDateDaysAgo(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        btnSaveMood.setOnClickListener { saveMoodEntry() }
    }

    private fun saveMoodEntry() {
        val note = etMoodNote.text.toString().trim()
        val newEntry = MoodEntry(
            id = (moodEntries.maxOfOrNull { it.id } ?: 0) + 1,
            emoji = selectedMood,
            moodLevel = selectedMoodLevel,
            note = note,
            timestamp = DateUtils.getCurrentTime(),
            date = DateUtils.getCurrentDate()
        )

        // Maintain single entry for "today"
        val today = DateUtils.getCurrentDate()
        val existingIndex = moodEntries.indexOfFirst { it.date == today }
        if (existingIndex >= 0) {
            moodEntries[existingIndex] = newEntry
            moodEntriesAdapter.notifyItemChanged(existingIndex)
        } else {
            moodEntries.add(0, newEntry)
            moodEntriesAdapter.notifyItemInserted(0)
            rvMoodEntries.scrollToPosition(0)
        }

        // Persist + reflect in header
        saveMoodEntries()
        dataManager.setTodayMood(selectedMood)

        etMoodNote.text.clear()
        toast("Mood saved! 🌟")
    }

    /** ===== Edit / Delete ===== */
    private fun showEditEntryDialog(position: Int, entry: MoodEntry) {
        // Build a simple custom view with emoji row + note field
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 8)
        }

        val emojis = listOf("😢", "😕", "😐", "😊", "😄")
        val emojiRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        var selectedEmoji = entry.emoji
        var selectedLevel = entry.moodLevel

        emojis.forEachIndexed { idx, e ->
            val tv = TextView(this).apply {
                text = e
                textSize = 28f
                setPadding(16, 8, 16, 8)
                setBackgroundResource(if (e == entry.emoji) R.drawable.mood_option_selected else R.drawable.mood_option_background)
                setOnClickListener {
                    // reset backgrounds
                    for (i in 0 until emojiRow.childCount) {
                        emojiRow.getChildAt(i).setBackgroundResource(R.drawable.mood_option_background)
                    }
                    it.setBackgroundResource(R.drawable.mood_option_selected)
                    selectedEmoji = e
                    selectedLevel = when (idx) { 0 -> 1; 1 -> 2; 2 -> 3; 3 -> 4; else -> 5 }
                }
            }
            emojiRow.addView(tv)
        }

        val noteInput = EditText(this).apply {
            setText(entry.note)
            hint = "Update your note (optional)"
            setPadding(24, 24, 24, 24)
        }

        container.addView(
            emojiRow,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        )
        container.addView(noteInput)

        AlertDialog.Builder(this)
            .setTitle("Edit mood entry")
            .setView(container)
            .setPositiveButton("Save") { dlg, _ ->
                val updated = entry.copy(
                    emoji = selectedEmoji,
                    moodLevel = selectedLevel,
                    note = noteInput.text.toString().trim()
                )
                moodEntries[position] = updated
                moodEntriesAdapter.updateAt(position, updated)
                saveMoodEntries()
                // If it's today's entry, update header mood
                if (updated.date == DateUtils.getCurrentDate()) {
                    dataManager.setTodayMood(updated.emoji)
                }
                toast("Updated ✓")
                dlg.dismiss()
            }
            .setNegativeButton("Cancel") { dlg, _ -> dlg.dismiss() }
            .show()
    }

    private fun deleteEntry(position: Int, entry: MoodEntry) {
        AlertDialog.Builder(this)
            .setTitle("Delete this entry?")
            .setMessage("This cannot be undone.")
            .setPositiveButton("Delete") { dlg, _ ->
                moodEntriesAdapter.removeAt(position) // mutates list + notifies
                saveMoodEntries() // commit synchronously
                toast("Deleted")
                dlg.dismiss()
            }
            .setNegativeButton("Cancel") { dlg, _ -> dlg.dismiss() }
            .show()
    }

    /** ===== Persistence (SharedPreferences JSON; synchronous using commit()) ===== */
    private fun saveMoodEntries() {
        val arr = JSONArray()
        for (m in moodEntries) {
            val o = JSONObject().apply {
                put("id", m.id)
                put("emoji", m.emoji)
                put("moodLevel", m.moodLevel)
                put("note", m.note)
                put("timestamp", m.timestamp)
                put("date", m.date)
            }
            arr.put(o)
        }
        val json = arr.toString()
        getSharedPreferences("ZenTrackPrefs", MODE_PRIVATE)
            .edit()
            .putString("mood_entries_json", json)
            .commit() // sync so navigate-away doesn't resurrect old data
    }

    private fun readMoodEntries(): List<MoodEntry> {
        val json = getSharedPreferences("ZenTrackPrefs", MODE_PRIVATE)
            .getString("mood_entries_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            val list = ArrayList<MoodEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    MoodEntry(
                        id = o.optInt("id"),
                        emoji = o.optString("emoji"),
                        moodLevel = o.optInt("moodLevel"),
                        note = o.optString("note"),
                        timestamp = o.optString("timestamp"),
                        date = o.optString("date")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun setupNavigation() {
        navHome.setOnClickListener { startActivity(Intent(this, HomeActivity::class.java)) }
        navHabits.setOnClickListener { startActivity(Intent(this, HabitActivity::class.java)) }
        navMood.setOnClickListener { /* already here */ }
        navHydration.setOnClickListener { startActivity(Intent(this, HydrationActivity::class.java)) }
        navSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
    }

    override fun onResume() {
        super.onResume()
        // Reload to reflect edits/deletes made elsewhere (keeps UI truthful)
        val before = moodEntries.size
        val fresh = readMoodEntries()
        if (fresh.isNotEmpty()) {
            moodEntries.clear()
            moodEntries.addAll(fresh)
            moodEntriesAdapter.notifyDataSetChanged()
        } else if (before == 0) {
            // keep as-is if empty
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
