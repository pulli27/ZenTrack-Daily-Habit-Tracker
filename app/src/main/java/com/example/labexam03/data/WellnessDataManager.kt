// WellnessDataManager.kt - Helper class for managing app data
package com.example.labexam03.data


import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

class WellnessDataManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("ZenTrackPrefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_HABITS_COMPLETED_TODAY = "habits_completed_today"
        private const val KEY_TOTAL_HABITS = "total_habits"
        private const val KEY_TODAY_MOOD = "today_mood"
        private const val KEY_STEPS_TODAY = "steps_today"
        private const val KEY_WATER_INTAKE_TODAY = "water_intake_today"
        private const val KEY_DAILY_WATER_TARGET = "daily_water_target"
        private const val KEY_LAST_UPDATE_DATE = "last_update_date"
    }

    // User preferences
    fun getUserName(): String = sharedPreferences.getString(KEY_USER_NAME, "User") ?: "User"
    fun setUserName(name: String) = sharedPreferences.edit().putString(KEY_USER_NAME, name).apply()

    // Habits data
    fun getHabitsCompletedToday(): Int = sharedPreferences.getInt(KEY_HABITS_COMPLETED_TODAY, 0)
    fun setHabitsCompletedToday(count: Int) = sharedPreferences.edit().putInt(KEY_HABITS_COMPLETED_TODAY, count).apply()

    fun getTotalHabits(): Int = sharedPreferences.getInt(KEY_TOTAL_HABITS, 10)
    fun setTotalHabits(count: Int) = sharedPreferences.edit().putInt(KEY_TOTAL_HABITS, count).apply()

    fun getHabitsCompletionPercentage(): Int {
        val completed = getHabitsCompletedToday()
        val total = getTotalHabits()
        return if (total > 0) (completed * 100) / total else 0
    }

    // Mood data
    fun getTodayMood(): String = sharedPreferences.getString(KEY_TODAY_MOOD, "😐") ?: "😐"
    fun setTodayMood(mood: String) = sharedPreferences.edit().putString(KEY_TODAY_MOOD, mood).apply()

    // Steps data
    fun getStepsToday(): Int = sharedPreferences.getInt(KEY_STEPS_TODAY, 0)
    fun setStepsToday(steps: Int) = sharedPreferences.edit().putInt(KEY_STEPS_TODAY, steps).apply()

    // Water intake data
    fun getWaterIntakeToday(): Int = sharedPreferences.getInt(KEY_WATER_INTAKE_TODAY, 0)
    fun setWaterIntakeToday(glasses: Int) = sharedPreferences.edit().putInt(KEY_WATER_INTAKE_TODAY, glasses).apply()

    fun getDailyWaterTarget(): Int = sharedPreferences.getInt(KEY_DAILY_WATER_TARGET, 8)
    fun setDailyWaterTarget(glasses: Int) = sharedPreferences.edit().putInt(KEY_DAILY_WATER_TARGET, glasses).apply()

    fun incrementWaterIntake(): Boolean {
        val current = getWaterIntakeToday()
        val target = getDailyWaterTarget()
        return if (current < target) {
            setWaterIntakeToday(current + 1)
            true
        } else {
            false
        }
    }

    // Daily reset functionality
    fun checkAndResetDailyData() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastUpdateDate = sharedPreferences.getString(KEY_LAST_UPDATE_DATE, "")

        if (lastUpdateDate != today) {
            // Reset daily counters
            setHabitsCompletedToday(0)
            setWaterIntakeToday(0)
            setStepsToday(0)
            setTodayMood("😐")

            // Update last update date
            sharedPreferences.edit().putString(KEY_LAST_UPDATE_DATE, today).apply()
        }
    }
}

