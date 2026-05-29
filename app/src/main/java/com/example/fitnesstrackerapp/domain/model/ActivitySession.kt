package com.example.fitnesstrackerapp.domain.model

data class ActivitySession(
    val id: Long = 0,
    val type: ActivityType,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationMillis: Long,
    val distanceKm: Float,
    val caloriesBurned: Float,
    val averageSpeedKmph: Float,
    val steps: Int
)

enum class ActivityType {
    WALKING,
    RUNNING,
    CYCLING
}
