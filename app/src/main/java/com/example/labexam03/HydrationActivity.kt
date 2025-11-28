package com.example.labexam03

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.adapters.WaterIntakeAdapter
import com.example.labexam03.data.WellnessDataManager
import com.example.labexam03.model.WaterIntake
import com.example.labexam03.utils.DateUtils

class HydrationActivity : AppCompatActivity() {

    private lateinit var dataManager: WellnessDataManager
    private lateinit var waterIntakeAdapter: WaterIntakeAdapter

    // UI Components
    private lateinit var btnBack: ImageButton
    private lateinit var tvCurrentIntake: TextView
    private lateinit var tvProgressText: TextView
    private lateinit var tvBottleProgress: TextView
    private lateinit var vWaterLevel: View
    private lateinit var progressGoal: ProgressBar
    private lateinit var tvGoalProgress: TextView
    private lateinit var btnAddGlass: Button
    private lateinit var btnCustomAmount: Button
    private lateinit var btnEditGoal: Button
    private lateinit var switchReminders: Switch
    private lateinit var tvReminderStatus: TextView
    private lateinit var rvIntakeHistory: RecyclerView

    // Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHydration: LinearLayout
    private lateinit var navSettings: LinearLayout

    private val intakeHistory = mutableListOf<WaterIntake>()
    private var currentIntake = 0
    private var dailyGoal = 8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.hydration)

        // Initialize data manager
        dataManager = WellnessDataManager(this)

        // Initialize views
        initViews()

        // Setup RecyclerView
        setupRecyclerView()

        // Load hydration data
        loadHydrationData()

        // Setup click listeners
        setupClickListeners()

        // Setup navigation
        setupNavigation()

        // Update UI
        updateHydrationDisplay()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvCurrentIntake = findViewById(R.id.tvCurrentIntake)
        tvProgressText = findViewById(R.id.tvProgressText)
        tvBottleProgress = findViewById(R.id.tvBottleProgress)
        vWaterLevel = findViewById(R.id.vWaterLevel)
        progressGoal = findViewById(R.id.progressGoal)
        tvGoalProgress = findViewById(R.id.tvGoalProgress)
        btnAddGlass = findViewById(R.id.btnAddGlass)
        btnCustomAmount = findViewById(R.id.btnCustomAmount)
        btnEditGoal = findViewById(R.id.btnEditGoal)
        switchReminders = findViewById(R.id.switchReminders)
        tvReminderStatus = findViewById(R.id.tvReminderStatus)
        rvIntakeHistory = findViewById(R.id.rvIntakeHistory)

        // Navigation
        navHome = findViewById(R.id.navHome)
        navHabits = findViewById(R.id.navHabits)
        navMood = findViewById(R.id.navMood)
        navHydration = findViewById(R.id.navHydration)
        navSettings = findViewById(R.id.navSettings)
    }

    private fun setupRecyclerView() {
        waterIntakeAdapter = WaterIntakeAdapter(intakeHistory) { intake ->
            deleteWaterIntake(intake)
        }

        rvIntakeHistory.apply {
            layoutManager = LinearLayoutManager(this@HydrationActivity)
            adapter = waterIntakeAdapter
        }
    }

    private fun loadHydrationData() {
        // Load current intake and goal from data manager
        currentIntake = dataManager.getWaterIntakeToday()
        dailyGoal = dataManager.getDailyWaterTarget()

        // Load reminder settings
        val remindersEnabled = getSharedPreferences("ZenTrackPrefs", MODE_PRIVATE)
            .getBoolean("hydration_reminders_enabled", true)
        switchReminders.isChecked = remindersEnabled

        val reminderInterval = getSharedPreferences("ZenTrackPrefs", MODE_PRIVATE)
            .getInt("hydration_reminder_interval", 2)
        tvReminderStatus.text = "Get notified every $reminderInterval hours"

        // Load today's intake history
        intakeHistory.clear()
        intakeHistory.addAll(getTodayIntakeHistory())
        waterIntakeAdapter.notifyDataSetChanged()
    }

    private fun getTodayIntakeHistory(): List<WaterIntake> {
        // In a real app, this would come from SharedPreferences or local storage
        // For demo, creating sample data based on current intake
        val history = mutableListOf<WaterIntake>()

        if (currentIntake > 0) {
            val times = arrayOf("9:00 AM", "12:15 PM", "2:30 PM", "4:45 PM", "6:00 PM", "8:15 PM", "9:30 PM", "10:45 PM")

            for (i in 0 until currentIntake) {
                history.add(
                    WaterIntake(
                        id = i + 1,
                        amount = 1.0f,
                        unit = "glass",
                        timestamp = times.getOrNull(i) ?: "${9 + i}:00 AM",
                        date = DateUtils.getCurrentDate()
                    )
                )
            }
        }

        return history.reversed() // Show most recent first
    }

    private fun updateHydrationDisplay() {
        // Update main intake display
        tvCurrentIntake.text = "$currentIntake / $dailyGoal"

        // Calculate percentage
        val percentage = if (dailyGoal > 0) (currentIntake * 100) / dailyGoal else 0

        // Update progress text
        tvProgressText.text = "$percentage% of daily goal complete"
        tvBottleProgress.text = "$percentage%"

        // Update goal progress
        tvGoalProgress.text = "$currentIntake of $dailyGoal glasses completed ($percentage%)"
        progressGoal.progress = percentage

        // Update water level visualization
        updateWaterLevel(percentage)

        // Update data manager
        dataManager.setWaterIntakeToday(currentIntake)
    }

    private fun updateWaterLevel(percentage: Int) {
        // Calculate height based on percentage (max height 200dp, min 15dp)
        val maxHeight = resources.getDimensionPixelSize(R.dimen.water_bottle_height) - 16 // Account for padding
        val minHeight = 15
        val targetHeight = minHeight + ((maxHeight - minHeight) * percentage / 100)

        // Animate water level change
        val layoutParams = vWaterLevel.layoutParams
        layoutParams.height = targetHeight
        vWaterLevel.layoutParams = layoutParams
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnAddGlass.setOnClickListener {
            addWaterGlass(1)
        }

        btnCustomAmount.setOnClickListener {
            showCustomAmountDialog()
        }

        btnEditGoal.setOnClickListener {
            showEditGoalDialog()
        }

        switchReminders.setOnCheckedChangeListener { _, isChecked ->
            saveReminderSetting(isChecked)
            showFeedback(if (isChecked) "Reminders enabled! 🔔" else "Reminders disabled")
        }
    }

    private fun addWaterGlass(amount: Int) {
        if (currentIntake < dailyGoal) {
            currentIntake += amount

            // Add to history
            val newIntake = WaterIntake(
                id = intakeHistory.size + 1,
                amount = amount.toFloat(),
                unit = if (amount == 1) "glass" else "glasses",
                timestamp = DateUtils.getCurrentTime(),
                date = DateUtils.getCurrentDate()
            )

            intakeHistory.add(0, newIntake) // Add to beginning
            waterIntakeAdapter.notifyItemInserted(0)

            // Update display
            updateHydrationDisplay()

            // Show encouraging feedback
            showEncouragingFeedback()

        } else {
            showFeedback("Daily goal already reached! 🎉")
        }
    }

    private fun showCustomAmountDialog() {
        val input = EditText(this)
        input.hint = "Enter amount (in glasses)"
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

        AlertDialog.Builder(this)
            .setTitle("Add Custom Amount")
            .setMessage("How many glasses of water did you drink?")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val amountText = input.text.toString().trim()
                if (amountText.isNotEmpty()) {
                    try {
                        val amount = amountText.toFloat().toInt()
                        if (amount > 0 && amount <= 10) {
                            addWaterGlass(amount)
                        } else {
                            showFeedback("Please enter a valid amount (1-10 glasses)")
                        }
                    } catch (e: NumberFormatException) {
                        showFeedback("Please enter a valid number")
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditGoalDialog() {
        val goals = arrayOf("6 glasses", "7 glasses", "8 glasses", "9 glasses", "10 glasses", "12 glasses")
        val goalValues = arrayOf(6, 7, 8, 9, 10, 12)

        val currentIndex = goalValues.indexOf(dailyGoal)

        AlertDialog.Builder(this)
            .setTitle("Edit Daily Goal")
            .setSingleChoiceItems(goals, currentIndex) { dialog, which ->
                dailyGoal = goalValues[which]
                dataManager.setDailyWaterTarget(dailyGoal)
                updateHydrationDisplay()
                showFeedback("Daily goal updated to $dailyGoal glasses! 🎯")
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteWaterIntake(intake: WaterIntake) {
        AlertDialog.Builder(this)
            .setTitle("Delete Entry")
            .setMessage("Remove this water intake entry?")
            .setPositiveButton("Delete") { _, _ ->
                val position = intakeHistory.indexOf(intake)
                if (position != -1) {
                    intakeHistory.removeAt(position)
                    waterIntakeAdapter.notifyItemRemoved(position)

                    // Update current intake
                    currentIntake = maxOf(0, currentIntake - intake.amount.toInt())
                    updateHydrationDisplay()

                    showFeedback("Entry deleted")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveReminderSetting(enabled: Boolean) {
        getSharedPreferences("ZenTrackPrefs", MODE_PRIVATE)
            .edit()
            .putBoolean("hydration_reminders_enabled", enabled)
            .apply()
    }

    private fun showEncouragingFeedback() {
        val percentage = if (dailyGoal > 0) (currentIntake * 100) / dailyGoal else 0

        val message = when {
            percentage >= 100 -> "Excellent! Daily goal achieved! 🏆"
            percentage >= 75 -> "Almost there! Keep it up! 💪"
            percentage >= 50 -> "Great progress! You're halfway! 🎯"
            percentage >= 25 -> "Good job! Keep hydrating! 💧"
            else -> "Great start! Every glass counts! ✨"
        }

        showFeedback(message)
    }

    private fun showFeedback(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun setupNavigation() {
        navHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))

        }

        navHabits.setOnClickListener {
            startActivity(Intent(this, HabitActivity::class.java))
        }

        navMood.setOnClickListener {
            startActivity(Intent(this, MoodJournalActivity::class.java))
        }

        navHydration.setOnClickListener {
            // Already on habits page
        }
        navSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }


    }

    override fun onResume() {
        super.onResume()
        loadHydrationData()
        updateHydrationDisplay()
    }
}