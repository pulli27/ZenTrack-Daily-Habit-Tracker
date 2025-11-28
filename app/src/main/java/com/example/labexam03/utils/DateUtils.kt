package com.example.labexam03.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    fun getCurrentDate(): String = dateFormat.format(Date())
    fun getCurrentTime(): String = timeFormat.format(Date())
    fun getCurrentDateTime(): String = dateTimeFormat.format(Date())
    fun getDisplayDate(): String = displayDateFormat.format(Date())

    fun getGreeting(): String {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (currentHour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
    }

    fun formatSteps(steps: Int): String {
        return String.format(Locale.getDefault(), "%,d", steps)
    }

    fun getDaysInWeek(): List<String> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        val days = mutableListOf<String>()
        for (i in 0..6) {
            days.add(SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time))
            calendar.add(Calendar.DAY_OF_WEEK, 1)
        }
        return days
    }
}