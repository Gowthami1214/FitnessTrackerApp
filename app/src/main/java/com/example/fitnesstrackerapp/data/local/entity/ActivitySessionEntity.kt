package com.example.fitnesstrackerapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fitnesstrackerapp.domain.model.ActivitySession
import com.example.fitnesstrackerapp.domain.model.ActivityType

@Entity(tableName = "activity_sessions")
data class ActivitySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // WALKING, RUNNING, CYCLING
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationMillis: Long,
    val distanceKm: Float,
    val caloriesBurned: Float,
    val averageSpeedKmph: Float,
    val steps: Int
) {
    fun toDomain(): ActivitySession = ActivitySession(
        id = id,
        type = ActivityType.valueOf(type),
        startTimeMillis = startTimeMillis,
        endTimeMillis = endTimeMillis,
        durationMillis = durationMillis,
        distanceKm = distanceKm,
        caloriesBurned = caloriesBurned,
        averageSpeedKmph = averageSpeedKmph,
        steps = steps
    )

    companion object {
        fun fromDomain(domain: ActivitySession): ActivitySessionEntity = ActivitySessionEntity(
            id = domain.id,
            type = domain.type.name,
            startTimeMillis = domain.startTimeMillis,
            endTimeMillis = domain.endTimeMillis,
            durationMillis = domain.durationMillis,
            distanceKm = domain.distanceKm,
            caloriesBurned = domain.caloriesBurned,
            averageSpeedKmph = domain.averageSpeedKmph,
            steps = domain.steps
        )
    }
}
