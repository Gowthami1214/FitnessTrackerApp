package com.example.fitnesstrackerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fitnesstrackerapp.data.local.entity.ActivitySessionEntity
import com.example.fitnesstrackerapp.data.local.entity.DailyActivityEntity
import com.example.fitnesstrackerapp.data.local.entity.BadgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {

    // Daily Activities
    @Query("SELECT * FROM daily_activities WHERE date = :date LIMIT 1")
    fun getDailyActivityForDate(date: String): Flow<DailyActivityEntity?>

    @Query("SELECT * FROM daily_activities ORDER BY date DESC")
    fun getDailyActivityHistory(): Flow<List<DailyActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDailyActivity(activity: DailyActivityEntity)

    // Activity Sessions
    @Query("SELECT * FROM activity_sessions ORDER BY startTimeMillis DESC")
    fun getAllActivitySessions(): Flow<List<ActivitySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivitySession(session: ActivitySessionEntity): Long

    @Query("DELETE FROM activity_sessions WHERE id = :sessionId")
    suspend fun deleteActivitySession(sessionId: Long)

    // Badges
    @Query("SELECT * FROM badges")
    fun getAllBadges(): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadges(badges: List<BadgeEntity>)

    @Query("UPDATE badges SET isUnlocked = 1, unlockDateMillis = :unlockDateMillis WHERE id = :badgeId")
    suspend fun unlockBadge(badgeId: String, unlockDateMillis: Long)
}
