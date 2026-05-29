package com.example.fitnesstrackerapp.domain.model

data class DailyActivity(
    val date: String, // format: "yyyy-MM-dd"
    val steps: Int,
    val distanceKm: Float,
    val caloriesBurned: Float,
    val activeMinutes: Int
)
