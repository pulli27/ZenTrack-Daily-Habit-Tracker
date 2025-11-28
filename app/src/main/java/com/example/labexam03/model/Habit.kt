package com.example.labexam03.model

data class Habit(
    val id: Int,
    val name: String,
    val icon: String,
    val description: String,
    var isCompleted: Boolean = false,
    val createdDate: String,
    var streak: Int = 0
)
