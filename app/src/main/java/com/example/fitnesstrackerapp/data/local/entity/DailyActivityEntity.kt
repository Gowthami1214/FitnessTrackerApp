package com.example.fitnesstrackerapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fitnesstrackerapp.domain.model.DailyActivity

@Entity(tableName = "daily_activities")
data class DailyActivityEntity(
    @PrimaryKey val date: String, // "yyyy-MM-dd"
    val steps: Int,
    val distanceKm: Float,
    val caloriesBurned: Float,
    val activeMinutes: Int
) {
    fun toDomain(): DailyActivity = DailyActivity(
        date = date,
        steps = steps,
        distanceKm = distanceKm,
        caloriesBurned = caloriesBurned,
        activeMinutes = activeMinutes
    )

    companion object {
        fun fromDomain(domain: DailyActivity): DailyActivityEntity = DailyActivityEntity(
            date = domain.date,
            steps = domain.steps,
            distanceKm = domain.distanceKm,
            caloriesBurned = domain.caloriesBurned,
            activeMinutes = domain.activeMinutes
        )
    }
}
