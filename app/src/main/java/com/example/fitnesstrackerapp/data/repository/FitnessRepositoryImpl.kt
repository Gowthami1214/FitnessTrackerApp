package com.example.fitnesstrackerapp.data.repository

import com.example.fitnesstrackerapp.data.local.dao.FitnessDao
import com.example.fitnesstrackerapp.data.local.entity.ActivitySessionEntity
import com.example.fitnesstrackerapp.data.local.entity.DailyActivityEntity
import com.example.fitnesstrackerapp.data.local.entity.BadgeEntity
import com.example.fitnesstrackerapp.domain.model.ActivitySession
import com.example.fitnesstrackerapp.domain.model.Badge
import com.example.fitnesstrackerapp.domain.model.DailyActivity
import com.example.fitnesstrackerapp.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FitnessRepositoryImpl @Inject constructor(
    private val fitnessDao: FitnessDao
) : FitnessRepository {

    private val defaultBadges = listOf(
        Badge("first_step", "First Step", "Logged your first steps in the app!", "ic_badge_steps", false),
        Badge("5k_club", "5K Achiever", "Completed 5,000 steps in a single day!", "ic_badge_5k", false),
        Badge("10k_club", "10K Goal", "Achieved your daily goal of 10,000 steps!", "ic_badge_10k", false),
        Badge("hydration_hero", "Hydration Hero", "Drank at least 2,000 ml of water in a day!", "ic_badge_water", false),
        Badge("streak_rookie", "Streak Rookie", "Maintained a 3-day active fitness streak!", "ic_badge_streak_3", false),
        Badge("elite_walker", "Elite Athlete", "Logged 3 total workout sessions!", "ic_badge_workout_3", false)
    )

    override fun getDailyActivityForDate(date: String): Flow<DailyActivity?> {
        return fitnessDao.getDailyActivityForDate(date).map { it?.toDomain() }
    }

    override fun getDailyActivityHistory(): Flow<List<DailyActivity>> {
        return fitnessDao.getDailyActivityHistory().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun insertOrUpdateDailyActivity(activity: DailyActivity) {
        fitnessDao.insertOrUpdateDailyActivity(DailyActivityEntity.fromDomain(activity))
        checkAndAwardBadges()
    }

    override suspend fun addStepsToDate(date: String, stepsToAdd: Int, heightCm: Float, weightKg: Float) {
        val existing = fitnessDao.getDailyActivityForDate(date).first()
        val newSteps = (existing?.steps ?: 0) + stepsToAdd

        // Formulas
        // Distance: heightCm * 0.415 (step length) / 100_000 (cm to km)
        val stepLengthKm = (heightCm * 0.415f) / 100000f
        val distance = newSteps * stepLengthKm

        // Calories: 0.04 kcal per step for average person (adjusted by weight)
        val MET = 3.5f // walking MET
        // kcal/min = (MET * 3.5 * weightKg) / 200
        // kcal/step = weightKg * 0.0005f (approx)
        val calories = newSteps * (weightKg * 0.00055f)

        // Active minutes: 1 minute per 100 steps
        val activeMinutes = newSteps / 100

        val updatedActivity = DailyActivityEntity(
            date = date,
            steps = newSteps,
            distanceKm = distance,
            caloriesBurned = calories,
            activeMinutes = activeMinutes
        )

        fitnessDao.insertOrUpdateDailyActivity(updatedActivity)
        checkAndAwardBadges()
    }

    override fun getAllActivitySessions(): Flow<List<ActivitySession>> {
        return fitnessDao.getAllActivitySessions().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun insertActivitySession(session: ActivitySession) {
        fitnessDao.insertActivitySession(ActivitySessionEntity.fromDomain(session))
        
        // Also add steps from session to the daily steps
        if (session.steps > 0) {
            val dateStr = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            // Just average profile params if not passed
            addStepsToDate(dateStr, session.steps, 170f, 70f)
        }
        checkAndAwardBadges()
    }

    override suspend fun deleteActivitySession(sessionId: Long) {
        fitnessDao.deleteActivitySession(sessionId)
    }

    override fun getStreakCount(): Flow<Int> {
        return fitnessDao.getDailyActivityHistory().map { historyList ->
            var streak = 0
            val formatter = DateTimeFormatter.ISO_DATE
            var checkDate = LocalDate.now()

            // Sort history ascending to find consecutive days
            val historyMap = historyList.associateBy { it.date }

            // Go backward from today
            while (true) {
                val dateStr = checkDate.format(formatter)
                val daily = historyMap[dateStr]
                
                // If daily steps exceed 8000 (generic goal check), count streak
                if (daily != null && daily.steps >= 8000) {
                    streak++
                    checkDate = checkDate.minusDays(1)
                } else {
                    // Check if they just haven't finished today's goal yet, don't break streak if they met it yesterday
                    if (checkDate == LocalDate.now()) {
                        checkDate = checkDate.minusDays(1)
                        continue
                    }
                    break
                }
            }
            streak
        }
    }

    override fun getBadges(): Flow<List<Badge>> {
        return flow {
            // First ensure badges are populated in the database
            val entityBadges = defaultBadges.map { BadgeEntity.fromDomain(it) }
            fitnessDao.insertBadges(entityBadges)
            
            fitnessDao.getAllBadges().collect { list ->
                emit(list.map { it.toDomain() })
            }
        }
    }

    override suspend fun unlockBadge(badgeId: String) {
        fitnessDao.unlockBadge(badgeId, System.currentTimeMillis())
    }

    override suspend fun checkAndAwardBadges() {
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        val todayActivity = fitnessDao.getDailyActivityForDate(todayStr).first()
        val allSessions = fitnessDao.getAllActivitySessions().first()
        val historyList = fitnessDao.getDailyActivityHistory().first()

        // 1. First Step Badge
        if (todayActivity != null && todayActivity.steps >= 1) {
            unlockBadge("first_step")
        }

        // 2. 5K Steps Badge
        if (todayActivity != null && todayActivity.steps >= 5000) {
            unlockBadge("5k_club")
        }

        // 3. 10K Steps Badge
        if (todayActivity != null && todayActivity.steps >= 10000) {
            unlockBadge("10k_club")
        }

        // 4. Elite Athlete (3 workout sessions)
        if (allSessions.size >= 3) {
            unlockBadge("elite_walker")
        }

        // 5. Streak Rookie (3-day active streak)
        var streak = 0
        var checkDate = LocalDate.now()
        val historyMap = historyList.associateBy { it.date }
        while (true) {
            val dateStr = checkDate.format(DateTimeFormatter.ISO_DATE)
            val daily = historyMap[dateStr]
            if (daily != null && daily.steps >= 8000) {
                streak++
                checkDate = checkDate.minusDays(1)
            } else {
                if (checkDate == LocalDate.now()) {
                    checkDate = checkDate.minusDays(1)
                    continue
                }
                break
            }
        }
        if (streak >= 3) {
            unlockBadge("streak_rookie")
        }
    }
}
