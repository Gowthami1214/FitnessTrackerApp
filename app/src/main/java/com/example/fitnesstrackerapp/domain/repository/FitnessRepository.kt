package com.example.fitnesstrackerapp.domain.repository

import com.example.fitnesstrackerapp.domain.model.ActivitySession
import com.example.fitnesstrackerapp.domain.model.DailyActivity
import com.example.fitnesstrackerapp.domain.model.Badge
import kotlinx.coroutines.flow.Flow

interface FitnessRepository {
    fun getDailyActivityForDate(date: String): Flow<DailyActivity?>
    fun getDailyActivityHistory(): Flow<List<DailyActivity>>
    suspend fun insertOrUpdateDailyActivity(activity: DailyActivity)
    suspend fun addStepsToDate(date: String, stepsToAdd: Int, heightCm: Float, weightKg: Float)
    
    fun getAllActivitySessions(): Flow<List<ActivitySession>>
    suspend fun insertActivitySession(session: ActivitySession)
    suspend fun deleteActivitySession(sessionId: Long)

    fun getStreakCount(): Flow<Int>
    fun getBadges(): Flow<List<Badge>>
    suspend fun unlockBadge(badgeId: String)
    suspend fun checkAndAwardBadges()
}
