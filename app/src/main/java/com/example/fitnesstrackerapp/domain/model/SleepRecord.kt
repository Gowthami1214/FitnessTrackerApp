package com.example.fitnesstrackerapp.domain.model

data class SleepRecord(
    val id: Long = 0,
    val date: String, // format: "yyyy-MM-dd"
    val durationHours: Float,
    val deepSleepMinutes: Int,
    val lightSleepMinutes: Int,
    val sleepQuality: String // "Excellent", "Good", "Fair", "Poor"
)
