package com.example.labexam03.model

data class WaterIntake(
    val id: Int,
    val amount: Float,
    val unit: String, // "glass", "glasses", "ml", "oz"
    val timestamp: String,
    val date: String
)