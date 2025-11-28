package com.example.labexam03

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.adapters.HabitsAdapter
import com.example.labexam03.data.WellnessDataManager
import com.example.labexam03.model.Habit
import com.example.labexam03.utils.DateUtils
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.progressindicator.CircularProgressIndicator
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitActivity : AppCompatActivity() {

    private lateinit var dataManager: WellnessDataManager
    private lateinit var habitAdapter: HabitsAdapter

    // UI
    private lateinit var btnBack: ImageButton
    private lateinit var progressHabits: CircularProgressIndicator
    private lateinit var tvProgressPercent: TextView
    private lateinit var tvProgressDetails: TextView
    private lateinit var tvStreakInfo: TextView
    private lateinit var btnAddHabit: MaterialButton
    private lateinit var rvHabits: RecyclerView

    // Bottom navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHydration: LinearLayout
    private lateinit var navSettings: LinearLayout

    // SharedPrefs keys
    private val PREFS_NAME = "ZenTrackPrefs"
    private val KEY_HABITS_JSON = "habits_json"
    private val KEY_HABITS_SEEDED = "habits_seeded"

    // Single source of truth (adapter gets this list reference)
    private val habitsList = mutableListOf<Habit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.habit)

        dataManager = WellnessDataManager(this)

        initViews()
        loadHabitsFromStorageOrSeed()
        setupRecyclerView()
        setupClickListeners()
        setupNavigation()
        updateProgressDisplay()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        progressHabits = findViewById(R.id.progressHabits)
        tvProgressPercent = findViewById(R.id.tvProgressPercent)
        tvProgressDetails = findViewById(R.id.tvProgressDetails)
        tvStreakInfo = findViewById(R.id.tvStreakInfo)
        btnAddHabit = findViewById(R.id.btnAddHabit)
        rvHabits = findViewById(R.id.rvHabits)

        navHome = findViewById(R.id.navHome)
        navHabits = findViewById(R.id.navHabits)
        navMood = findViewById(R.id.navMood)
        navHydration = findViewById(R.id.navHydration)
        navSettings = findViewById(R.id.navSettings)
    }

    /** Read persisted habits; seed ONCE if never seeded. */
    private fun loadHabitsFromStorageOrSeed() {
        val sp = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val loaded = readHabits()
        if (loaded.isNotEmpty()) {
            habitsList.clear()
            habitsList.addAll(loaded)
            return
        }

        // Nothing loaded: only seed if never seeded before.
        val alreadySeeded = sp.getBoolean(KEY_HABITS_SEEDED, false)
        if (!alreadySeeded) {
            habitsList.clear()
            habitsList.addAll(
                listOf(
                    Habit(1, "Drink 8 glasses of water", "💧", "Stay hydrated throughout the day", true,  DateUtils.getCurrentDate(), 12),
                    Habit(2, "Exercise for 30 minutes",   "🏃‍♂️", "Cardio, strength, or yoga",      true,  DateUtils.getCurrentDate(), 8),
                    Habit(3, "Meditate for 10 minutes",    "🧘‍♀️", "Mindfulness and breathing",       true,  DateUtils.getCurrentDate(), 15),
                    Habit(4, "Read for 20 minutes",        "📚",   "Books, articles, or learning",    false, DateUtils.getCurrentDate(), 3),
                    Habit(5, "Take daily vitamins",        "💊",   "Multi-vitamin and supplements",   false, DateUtils.getCurrentDate(), 20),
                    Habit(6, "Get 8 hours of sleep",       "😴",   "Quality rest and recovery",       false, DateUtils.getCurrentDate(), 2),
                    Habit(7, "Practice gratitude",         "🙏",   "Write 3 things you're grateful for", true, DateUtils.getCurrentDate(), 7),
                    Habit(8, "Eat 5 fruits/vegetables",    "🥗",   "Nutritious meals and snacks",     true,  DateUtils.getCurrentDate(), 4),
                    Habit(9, "Take a walk",                "🚶‍♂️", "Fresh air and light exercise",     true,  DateUtils.getCurrentDate(), 6),
                    Habit(10,"Practice deep breathing",    "🌬️",  "Stress relief and relaxation",     true,  DateUtils.getCurrentDate(), 9)
                )
            )
            // Seed times for the seeded items once
            val now = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            habitsList.forEach { putHabitTime(it.id, now) }

            saveHabits()
            sp.edit().putBoolean(KEY_HABITS_SEEDED, true).commit() // mark as seeded once
        } else {
            // Already seeded and nothing loaded => keep list empty (do NOT reseed)
            habitsList.clear()
        }
    }

    private fun setupRecyclerView() {
        habitAdapter = HabitsAdapter(
            habitsList,
            onHabitCheck = { habit, isChecked -> onHabitCheckChanged(habit, isChecked) },
            onEditHabit = { position, habit -> showEditHabitSheet(position, habit) },
            onDeleteHabit = { position, habit -> deleteHabit(position, habit) }
        )
        rvHabits.apply {
            layoutManager = LinearLayoutManager(this@HabitActivity)
            adapter = habitAdapter
            setHasFixedSize(false)
        }
    }

    private fun onHabitCheckChanged(habit: Habit, isChecked: Boolean) {
        // Adapter already toggled isCompleted. We only adjust streak/progress and persist.
        if (isChecked) habit.streak += 1
        updateProgressDisplay()
        updateMainStats()
        saveHabits()
        if (isChecked) {
            val msgs = arrayOf("Great job! 🎉","Keep it up! 💪","You're on fire! 🔥","Awesome progress! ⭐","Well done! 👏")
            Toast.makeText(this, "${msgs.random()} ${habit.name}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateProgressDisplay() {
        val completed = habitsList.count { it.isCompleted }
        val total = habitsList.size
        val percent = if (total > 0) (completed * 100) / total else 0

        progressHabits.setProgressCompat(percent, true)
        tvProgressPercent.text = "$percent%"
        tvProgressDetails.text = "$completed of $total habits completed"

        val maxStreak = habitsList.filter { it.isCompleted }.maxOfOrNull { it.streak } ?: 0
        tvStreakInfo.text = "🔥 $maxStreak day streak!"
    }

    private fun updateMainStats() {
        dataManager.setHabitsCompletedToday(habitsList.count { it.isCompleted })
        dataManager.setTotalHabits(habitsList.size)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        btnAddHabit.setOnClickListener { showAddHabitSheet() }
    }

    /** Create */
    private fun showAddHabitSheet() {
        val sheet = BottomSheetDialog(this)
        val v = layoutInflater.inflate(R.layout.add_habit_sheet, null)
        sheet.setContentView(v)

        val etName = v.findViewById<EditText>(R.id.etHabitName)
        val tvCount = v.findViewById<TextView>(R.id.tvNameCount)
        val etDesc = v.findViewById<EditText>(R.id.etHabitDesc)
        val switchReminder = v.findViewById<MaterialSwitch>(R.id.switchReminder)
        val tvReminderLabel = v.findViewById<TextView>(R.id.tvReminderLabel)
        tvReminderLabel.setOnClickListener { switchReminder?.toggle() }

        val iconGrid = v.findViewById<android.widget.GridLayout>(R.id.iconGrid)
        var selectedIcon = "💧"

        fun emojiFrom(card: MaterialCardView): String {
            val tv = (card.getChildAt(0) as? TextView)
            return tv?.text?.toString() ?: "✨"
        }

        fun updateSelection(card: MaterialCardView) {
            val sel = ContextCompat.getColor(this, R.color.accent_color)
            val clear = ContextCompat.getColor(this, android.R.color.transparent)
            for (i in 0 until (iconGrid?.childCount ?: 0)) {
                val child = iconGrid?.getChildAt(i) as? MaterialCardView ?: continue
                child.strokeWidth = 2
                child.strokeColor = if (child == card) sel else clear
            }
            selectedIcon = emojiFrom(card)
        }

        if (iconGrid != null) {
            for (i in 0 until iconGrid.childCount) {
                (iconGrid.getChildAt(i) as? MaterialCardView)?.setOnClickListener { view ->
                    updateSelection(view as MaterialCardView)
                }
            }
            (iconGrid.getChildAt(0) as? MaterialCardView)?.let { updateSelection(it) }
        }

        etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                tvCount.text = "${s?.length ?: 0}/50"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        v.findViewById<MaterialButton>(R.id.btnCancel).setOnClickListener { sheet.dismiss() }
        v.findViewById<MaterialButton>(R.id.btnCreate).setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isEmpty()) {
                etName.error = "Required"
                return@setOnClickListener
            }

            val newHabit = Habit(
                id = (habitsList.maxOfOrNull { it.id } ?: 0) + 1,
                name = name,
                icon = selectedIcon,
                description = etDesc.text.toString().trim(),
                isCompleted = false,
                createdDate = DateUtils.getCurrentDate(),
                streak = 0
            )

            // Store real creation time for display
            val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            putHabitTime(newHabit.id, timeStr)

            // Add ONLY via adapter (adapter holds the list reference)
            habitAdapter.add(newHabit)
            rvHabits.scrollToPosition(habitsList.lastIndex)

            updateProgressDisplay()
            updateMainStats()
            saveHabits()
            Toast.makeText(this, "Habit created 🎉", Toast.LENGTH_SHORT).show()
            sheet.dismiss()
        }

        sheet.show()
    }

    /** Edit */
    private fun showEditHabitSheet(position: Int, habit: Habit) {
        val sheet = BottomSheetDialog(this)
        val v = layoutInflater.inflate(R.layout.add_habit_sheet, null)
        sheet.setContentView(v)

        val etName = v.findViewById<EditText>(R.id.etHabitName)
        val tvCount = v.findViewById<TextView>(R.id.tvNameCount)
        val etDesc = v.findViewById<EditText>(R.id.etHabitDesc)

        // Prefill
        etName.setText(habit.name)
        etDesc.setText(habit.description)
        tvCount.text = "${habit.name.length}/50"

        var selectedIcon = habit.icon
        val iconGrid = v.findViewById<android.widget.GridLayout>(R.id.iconGrid)

        fun emojiFrom(card: MaterialCardView): String {
            val tv = (card.getChildAt(0) as? TextView)
            return tv?.text?.toString() ?: selectedIcon
        }
        fun updateSelection(card: MaterialCardView) {
            val sel = ContextCompat.getColor(this, R.color.accent_color)
            val clear = ContextCompat.getColor(this, android.R.color.transparent)
            for (i in 0 until (iconGrid?.childCount ?: 0)) {
                val child = iconGrid?.getChildAt(i) as? MaterialCardView ?: continue
                child.strokeWidth = 2
                child.strokeColor = if (child == card) sel else clear
            }
            selectedIcon = emojiFrom(card)
        }
        if (iconGrid != null) {
            for (i in 0 until iconGrid.childCount) {
                (iconGrid.getChildAt(i) as? MaterialCardView)?.setOnClickListener { view ->
                    updateSelection(view as MaterialCardView)
                }
            }
        }

        v.findViewById<MaterialButton>(R.id.btnCancel).setOnClickListener { sheet.dismiss() }
        v.findViewById<MaterialButton>(R.id.btnCreate).apply {
            text = "Save"
            setOnClickListener {
                val name = etName.text.toString().trim()
                if (name.isEmpty()) {
                    etName.error = "Required"
                    return@setOnClickListener
                }
                val updated = habit.copy(
                    name = name,
                    icon = selectedIcon,
                    description = etDesc.text.toString().trim()
                )
                habitAdapter.updateAt(position, updated)

                updateProgressDisplay()
                updateMainStats()
                saveHabits()
                Toast.makeText(this@HabitActivity, "Habit updated ✓", Toast.LENGTH_SHORT).show()
                sheet.dismiss()
            }
        }

        sheet.show()
    }

    /** Delete */
    private fun deleteHabit(position: Int, habit: Habit) {
        habitAdapter.removeAt(position)
        removeHabitTime(habit.id) // also delete its saved display time

        updateProgressDisplay()
        updateMainStats()
        saveHabits()
        Toast.makeText(this, "Deleted: ${habit.name}", Toast.LENGTH_SHORT).show()
    }

    private fun setupNavigation() {
        navHome.setOnClickListener { startActivity(Intent(this, HomeActivity::class.java)) }
        navHabits.setOnClickListener { /* already here */ }
        navMood.setOnClickListener { startActivity(Intent(this, MoodJournalActivity::class.java)) }
        navHydration.setOnClickListener { startActivity(Intent(this, HydrationActivity::class.java)) }
        navSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
    }

    /** Replace in-memory list with the latest persisted list and refresh UI. */
    private fun refreshHabitsFromStorage() {
        val latest = readHabits()
        habitsList.clear()
        habitsList.addAll(latest)
        habitAdapter.notifyDataSetChanged()
        updateProgressDisplay()
    }

    override fun onResume() {
        super.onResume()
        // Ensure UI reflects persisted state (deleted stays deleted when you come back)
        refreshHabitsFromStorage()
    }

    /** Persist the whole list as JSON — use commit() so navigation sees the latest state immediately. */
    private fun saveHabits() {
        val arr = JSONArray()
        for (h in habitsList) {
            val o = JSONObject().apply {
                put("id", h.id)
                put("name", h.name)
                put("icon", h.icon)
                put("description", h.description)
                put("isCompleted", h.isCompleted)
                put("createdDate", h.createdDate)
                put("streak", h.streak)
            }
            arr.put(o)
        }
        val json = arr.toString()
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .putString(KEY_HABITS_JSON, json)
            .commit() // synchronous to avoid “deleted reappears” after navigation
    }

    /** Load list from JSON in SharedPreferences. */
    private fun readHabits(): List<Habit> {
        val json = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getString(KEY_HABITS_JSON, null) ?: return emptyList()

        return try {
            val arr = JSONArray(json)
            val result = ArrayList<Habit>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                result.add(
                    Habit(
                        id = o.optInt("id"),
                        name = o.optString("name"),
                        icon = o.optString("icon"),
                        description = o.optString("description"),
                        isCompleted = o.optBoolean("isCompleted"),
                        createdDate = o.optString("createdDate"),
                        streak = o.optInt("streak")
                    )
                )
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Per-habit time helpers (stored separately for easy read in adapter). */
    private fun putHabitTime(id: Int, time: String) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .putString("habit_time_$id", time)
            .commit() // sync write so adapter sees it immediately
    }

    private fun removeHabitTime(id: Int) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .remove("habit_time_$id")
            .commit()
    }
}
