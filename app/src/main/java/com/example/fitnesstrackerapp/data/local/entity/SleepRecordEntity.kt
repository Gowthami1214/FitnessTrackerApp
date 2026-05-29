package com.example.fitnesstrackerapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fitnesstrackerapp.domain.model.SleepRecord

@Entity(tableName = "sleep_records")
data class SleepRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // "yyyy-MM-dd"
    val durationHours: Float,
    val deepSleepMinutes: Int,
    val lightSleepMinutes: Int,
    val sleepQuality: String
) {
    fun toDomain(): SleepRecord = SleepRecord(
        id = id,
        date = date,
        durationHours = durationHours,
        deepSleepMinutes = deepSleepMinutes,
        lightSleepMinutes = lightSleepMinutes,
        sleepQuality = sleepQuality
    )

    companion object {
        fun fromDomain(domain: SleepRecord): SleepRecordEntity = SleepRecordEntity(
            id = domain.id,
            date = domain.date,
            durationHours = domain.durationHours,
            deepSleepMinutes = domain.deepSleepMinutes,
            lightSleepMinutes = domain.lightSleepMinutes,
            sleepQuality = domain.sleepQuality
        )
    }
}
