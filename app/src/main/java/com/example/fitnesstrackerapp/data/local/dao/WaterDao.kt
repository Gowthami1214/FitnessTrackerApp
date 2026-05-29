package com.example.fitnesstrackerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fitnesstrackerapp.data.local.entity.WaterIntakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {

    @Query("SELECT * FROM water_intakes WHERE date = :date ORDER BY id DESC")
    fun getWaterIntakeForDate(date: String): Flow<List<WaterIntakeEntity>>

    @Query("SELECT SUM(amountMl) FROM water_intakes WHERE date = :date")
    fun getTotalWaterIntakeForDate(date: String): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterIntake(waterIntake: WaterIntakeEntity): Long

    @Query("DELETE FROM water_intakes WHERE id = :id")
    suspend fun deleteWaterIntake(id: Long)

    @Query("DELETE FROM water_intakes WHERE date = :date")
    suspend fun clearWaterIntakeForDate(date: String)
}
