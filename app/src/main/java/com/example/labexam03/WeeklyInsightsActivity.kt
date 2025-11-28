// app/src/main/java/com/example/labexam03/WeeklyInsightsActivity.kt
package com.example.labexam03

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.labexam03.model.WeeklyAnalytics
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

class WeeklyInsightsActivity : AppCompatActivity() {
    private lateinit var btnBack: ImageButton
    private lateinit var btnPreviousWeek: ImageButton
    private lateinit var btnNextWeek: ImageButton
    private lateinit var tvWeekRange: TextView

    private lateinit var tvHabitsAverage: TextView
    private lateinit var tvMoodAverage: TextView
    private lateinit var tvWaterAverage: TextView
    private lateinit var tvStepsAverage: TextView


    private var currentWeekOffset = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.weekly_insight)

        initViews()
        loadWeeklyData()
        setupClicks()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnPreviousWeek = findViewById(R.id.btnPreviousWeek)
        btnNextWeek = findViewById(R.id.btnNextWeek)
        tvWeekRange = findViewById(R.id.tvWeekRange)

        tvHabitsAverage = findViewById(R.id.tvHabitsAverage)
        tvMoodAverage = findViewById(R.id.tvMoodAverage)
        tvWaterAverage = findViewById(R.id.tvWaterAverage)
        tvStepsAverage = findViewById(R.id.tvStepsAverage)


    }

    private fun setupClicks() {
        btnBack.setOnClickListener { finish() }
        btnPreviousWeek.setOnClickListener { currentWeekOffset -= 1; loadWeeklyData() }
        btnNextWeek.setOnClickListener { if (currentWeekOffset < 0) { currentWeekOffset += 1; loadWeeklyData() } }
    }

    private fun loadWeeklyData() {
        updateWeekRange()

        val weekData =
            if (currentWeekOffset == 0)
                WeeklyAnalytics(73, 4.2f, 6.8f, 8200, 12, 0.8f, 0.3f, -1200)
            else
                WeeklyAnalytics(61, 3.9f, 6.0f, 9400, -5, -0.2f, -0.1f, 800)

        tvHabitsAverage.text = "${weekData.habitsAverage}%"
        tvMoodAverage.text = String.format(Locale.getDefault(), "%.1f", weekData.moodAverage)
        tvWaterAverage.text = String.format(Locale.getDefault(), "%.1f", weekData.waterAverage)
        tvStepsAverage.text = if (weekData.stepsAverage >= 1000)
            String.format(Locale.getDefault(), "%.1fK", weekData.stepsAverage / 1000f)
        else weekData.stepsAverage.toString()

        // feed the Weekly Mood Trend view from saved mood entries
        val (labels, levels) = getLast7DaysMoodFromPrefs()

    }

    private fun updateWeekRange() {
        val cal = Calendar.getInstance()
        cal.add(Calendar.WEEK_OF_YEAR, currentWeekOffset)
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val start = cal.time
        cal.add(Calendar.DAY_OF_WEEK, 6)
        val end = cal.time

        val df = SimpleDateFormat("MMM d", Locale.getDefault())
        val yf = SimpleDateFormat("yyyy", Locale.getDefault())
        tvWeekRange.text = "${df.format(start)} - ${df.format(end)}, ${yf.format(end)}"
    }

    private fun getLast7DaysMoodFromPrefs(): Pair<List<String>, List<Int>> {
        val prefs = getSharedPreferences("ZenTrackPrefs", MODE_PRIVATE)
        val json = prefs.getString("mood_entries_json", null)

        val dateToLevel = HashMap<String, Int>()
        if (!json.isNullOrEmpty()) {
            try {
                val arr = JSONArray(json)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val date = o.optString("date")      // yyyy-MM-dd
                    val level = o.optInt("moodLevel", 0)
                    if (date.isNotEmpty() && level in 1..5) dateToLevel[date] = level
                }
            } catch (_: Exception) {}
        }

        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val labelFmt = SimpleDateFormat("MMM dd", Locale.getDefault())
        val labels = ArrayList<String>(7)
        val levels = ArrayList<Int>(7)

        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }
        repeat(7) {
            val key = keyFmt.format(cal.time)
            labels.add(labelFmt.format(cal.time))
            levels.add(dateToLevel[key] ?: 0)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return labels to levels
    }
}
