package com.example.fitnesstrackerapp.data.repository

import com.example.fitnesstrackerapp.data.local.dao.WaterDao
import com.example.fitnesstrackerapp.data.local.entity.WaterIntakeEntity
import com.example.fitnesstrackerapp.domain.model.WaterIntake
import com.example.fitnesstrackerapp.domain.repository.WaterRepository
import com.example.fitnesstrackerapp.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaterRepositoryImpl @Inject constructor(
    private val waterDao: WaterDao,
    private val fitnessRepository: FitnessRepository // to award hydration badges
) : WaterRepository {

    override fun getWaterIntakeForDate(date: String): Flow<List<WaterIntake>> {
        return waterDao.getWaterIntakeForDate(date).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getTotalWaterIntakeForDate(date: String): Flow<Int> {
        return waterDao.getTotalWaterIntakeForDate(date).map { it ?: 0 }
    }

    override suspend fun addWaterIntake(date: String, amountMl: Int) {
        val entity = WaterIntakeEntity(
            date = date,
            amountMl = amountMl
        )
        waterDao.insertWaterIntake(entity)

        // Award badge if daily intake >= 2000 ml
        var currentTotal = 0
        waterDao.getWaterIntakeForDate(date).map { list ->
            list.sumOf { it.amountMl }
        }.collect { total ->
            currentTotal = total
            if (currentTotal >= 2000) {
                fitnessRepository.unlockBadge("hydration_hero")
            }
        }
    }

    override suspend fun deleteWaterIntake(id: Long) {
        waterDao.deleteWaterIntake(id)
    }

    override suspend fun clearWaterIntakeForDate(date: String) {
        waterDao.clearWaterIntakeForDate(date)
    }
}
