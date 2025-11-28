package com.example.labexam03

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.progressindicator.CircularProgressIndicator
import java.text.SimpleDateFormat
import java.util.*

class HomeActivity : AppCompatActivity() {

    private lateinit var sp: SharedPreferences

    // Header
    private lateinit var tvGreeting: TextView
    private lateinit var tvDate: TextView

    // Quick stats
    private lateinit var tvHabitsPercent: TextView
    private lateinit var tvTodayMood: TextView
    private lateinit var tvSteps: TextView

    // Progress ring + labels
    private lateinit var piHabits: CircularProgressIndicator
    private lateinit var tvProgressCenter: TextView
    private lateinit var tvHabitsSub: TextView

    // Hydration lines
    private lateinit var tvHydrationReminderSub: TextView
    private lateinit var tvHydrationSub: TextView

    // Bottom nav
    private lateinit var navHome: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHydration: LinearLayout
    private lateinit var navSettings: LinearLayout

    // Feature cards
    private lateinit var cvDailyHabits: CardView
    private lateinit var cvMoodJournal: CardView
    private lateinit var cvHydration: CardView
    private lateinit var cvHydrationReminder: CardView
    private lateinit var cvWeeklyInsights: CardView

    // Live updates
    private val spListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            "water_intake_today", "daily_water_target" -> {
                updateHydrationReminder()
                updateHydrationCard()
            }
            "habits_completed_today", "total_habits" -> loadStatsAndUpdateUI()
            "today_mood", "steps_today" -> loadStatsAndUpdateUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home)

        sp = getSharedPreferences("ZenTrackPrefs", MODE_PRIVATE)

        initViews()
        setupHeader()
        loadStatsAndUpdateUI()
        updateHydrationReminder()
        updateHydrationCard()
        setupClicks()
    }

    private fun initViews() {
        tvGreeting = findViewById(R.id.tvGreeting)
        tvDate = findViewById(R.id.tvDate)

        tvHabitsPercent = findViewById(R.id.tvHabitsPercent)
        tvTodayMood = findViewById(R.id.tvTodayMood)
        tvSteps = findViewById(R.id.tvSteps)

        piHabits = findViewById(R.id.piHabits)
        tvProgressCenter = findViewById(R.id.tvProgressCenter)
        tvHabitsSub = findViewById(R.id.tvHabitsSub)

        tvHydrationReminderSub = findViewById(R.id.tvHydrationReminderSub)
        tvHydrationSub = findViewById(R.id.tvHydrationSub)

        navHome = findViewById(R.id.navHome)
        navHabits = findViewById(R.id.navHabits)
        navMood = findViewById(R.id.navMood)
        navHydration = findViewById(R.id.navHydration)
        navSettings = findViewById(R.id.navSettings)

        cvDailyHabits = findViewById(R.id.cvDailyHabits)
        cvMoodJournal = findViewById(R.id.cvMoodJournal)
        cvHydration = findViewById(R.id.cvHydration)
        cvHydrationReminder = findViewById(R.id.cvHydrationReminder)
        cvWeeklyInsights = findViewById(R.id.cvWeeklyInsights)
    }

    private fun setupHeader() {
        val name = sp.getString("user_name", "Pulli") ?: "Pulli"
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greet = when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
        tvGreeting.text = "$greet, $name! 👋"

        val sdf = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        tvDate.text = sdf.format(Date())
    }

    private fun loadStatsAndUpdateUI() {
        val completed = sp.getInt("habits_completed_today", 0)
        val total = sp.getInt("total_habits", 0)
        val percent = if (total > 0) (completed * 100) / total else 0

        // progress ring + big % at top-left card
        piHabits.setProgressCompat(percent, true)
        tvProgressCenter.text = "$percent%"
        tvHabitsPercent.text = "$percent%"

        // auto-generated 2-line subtitle for Daily Habits
        val encouragement = when {
            total == 0 -> "Add a habit to get started!"
            percent == 100 -> "Perfect! 🎯"
            percent >= 75 -> "Keep up the great work!"
            percent >= 40 -> "Nice progress — you got this!"
            completed == 0 -> "A small start beats none!"
            else -> "You're on your way!"
        }
        tvHabitsSub.text = "${completed} of ${total} completed today\n$encouragement"

        // mood + steps
        tvTodayMood.text = sp.getString("today_mood", "😐") ?: "😐"
        val steps = sp.getInt("steps_today", 0)
        tvSteps.text = String.format(Locale.getDefault(), "%,d", steps)
    }

    /** Hydration banner (blue bar) */
    private fun updateHydrationReminder() {
        val cur = sp.getInt("water_intake_today", 0)
        val target = sp.getInt("daily_water_target", 8)
        tvHydrationReminderSub.text = "You've had $cur of $target glasses today"
    }

    /** Hydration feature card (bottom grid) */
    private fun updateHydrationCard() {
        val cur = sp.getInt("water_intake_today", 0)
        val target = sp.getInt("daily_water_target", 8)
        tvHydrationSub.text = "$cur / $target glasses today"
    }

    /** All navigation + taps here */
    private fun setupClicks() {
        // Cards
        cvDailyHabits.setOnClickListener {
            startActivity(Intent(this, HabitActivity::class.java))
        }
        cvMoodJournal.setOnClickListener {
            startActivity(Intent(this, MoodJournalActivity::class.java))
        }
        cvHydration.setOnClickListener {
            startActivity(Intent(this, HydrationActivity::class.java))
        }
        cvWeeklyInsights.setOnClickListener {
            startActivity(Intent(this, WeeklyInsightsActivity::class.java))
        }

        // Quick hydrate tap increments and refreshes lines
        cvHydrationReminder.setOnClickListener { incrementWaterIntake() }

        // Bottom nav
        navHome.setOnClickListener { /* already here */ }
        navHabits.setOnClickListener { startActivity(Intent(this, HabitActivity::class.java)) }
        navMood.setOnClickListener { startActivity(Intent(this, MoodJournalActivity::class.java)) }
        navHydration.setOnClickListener { startActivity(Intent(this, HydrationActivity::class.java)) }
        navSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
    }

    private fun incrementWaterIntake() {
        val cur = sp.getInt("water_intake_today", 0)
        val target = sp.getInt("daily_water_target", 8)
        if (cur < target) {
            sp.edit().putInt("water_intake_today", cur + 1).apply()
        }
        updateHydrationReminder()
        updateHydrationCard()
    }

    override fun onStart() {
        super.onStart()
        sp.registerOnSharedPreferenceChangeListener(spListener)
    }

    override fun onStop() {
        sp.unregisterOnSharedPreferenceChangeListener(spListener)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        loadStatsAndUpdateUI()
        updateHydrationReminder()
        updateHydrationCard()
    }
}
