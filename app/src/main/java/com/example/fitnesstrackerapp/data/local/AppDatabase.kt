package com.example.fitnesstrackerapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fitnesstrackerapp.data.local.dao.FitnessDao
import com.example.fitnesstrackerapp.data.local.dao.SleepDao
import com.example.fitnesstrackerapp.data.local.dao.WaterDao
import com.example.fitnesstrackerapp.data.local.entity.ActivitySessionEntity
import com.example.fitnesstrackerapp.data.local.entity.DailyActivityEntity
import com.example.fitnesstrackerapp.data.local.entity.SleepRecordEntity
import com.example.fitnesstrackerapp.data.local.entity.WaterIntakeEntity
import com.example.fitnesstrackerapp.data.local.entity.BadgeEntity

@Database(
    entities = [
        DailyActivityEntity::class,
        ActivitySessionEntity::class,
        WaterIntakeEntity::class,
        SleepRecordEntity::class,
        BadgeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fitnessDao(): FitnessDao
    abstract fun waterDao(): WaterDao
    abstract fun sleepDao(): SleepDao
}
