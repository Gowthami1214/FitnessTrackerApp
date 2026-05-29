package com.example.fitnesstrackerapp.domain.repository

import com.example.fitnesstrackerapp.domain.model.WaterIntake
import kotlinx.coroutines.flow.Flow

interface WaterRepository {
    fun getWaterIntakeForDate(date: String): Flow<List<WaterIntake>>
    fun getTotalWaterIntakeForDate(date: String): Flow<Int>
    suspend fun addWaterIntake(date: String, amountMl: Int)
    suspend fun deleteWaterIntake(id: Long)
    suspend fun clearWaterIntakeForDate(date: String)
}
