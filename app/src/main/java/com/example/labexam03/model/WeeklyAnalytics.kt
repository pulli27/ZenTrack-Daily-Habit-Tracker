package com.example.labexam03.model

data class WeeklyAnalytics(
    val habitsAverage: Int,
    val moodAverage: Float,
    val waterAverage: Float,
    val stepsAverage: Int,
    val habitsTrend: Int,
    val waterTrend: Float,
    val moodTrend: Float,
    val stepsTrend: Int
)