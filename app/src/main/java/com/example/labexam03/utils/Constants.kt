package com.example.labexam03.utils

object Constants {
    // Mood emojis
    val MOOD_EMOJIS = arrayOf("😢", "😕", "😐", "😊", "😄")

    // Default habits
    val DEFAULT_HABITS = arrayOf(
        "Drink 8 glasses of water",
        "Exercise for 30 minutes",
        "Meditate for 10 minutes",
        "Read for 20 minutes",
        "Take vitamins",
        "Get 8 hours of sleep",
        "Practice gratitude",
        "Eat 5 servings of fruits/vegetables",
        "Take a walk",
        "Practice deep breathing"
    )

    // Notification constants
    const val HYDRATION_NOTIFICATION_ID = 1001
    const val HABIT_REMINDER_NOTIFICATION_ID = 1002

    // SharedPreferences keys
    const val PREF_NOTIFICATIONS_ENABLED = "notifications_enabled"
    const val PREF_HYDRATION_REMINDER_INTERVAL = "hydration_reminder_interval"
    const val PREF_DAILY_STEP_GOAL = "daily_step_goal"
    const val PREF_FIRST_LAUNCH = "first_launch"
    const val PREF_USER_NAME = "user_name"
    const val PREF_MEMBER_SINCE = "member_since"

    // Default values
    const val DEFAULT_WATER_GOAL = 8
    const val DEFAULT_STEPS_GOAL = 10000
    const val DEFAULT_HYDRATION_INTERVAL = 2
    const val DEFAULT_USER_NAME = "User"
}