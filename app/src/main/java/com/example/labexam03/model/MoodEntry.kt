package com.example.labexam03.model

data class MoodEntry(
    val id: Int,
    val emoji: String,
    val moodLevel: Int, // 1-5 scale
    val note: String = "",
    val timestamp: String,
    val date: String
)