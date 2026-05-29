package com.example.fitnesstrackerapp.data.repository

import com.example.fitnesstrackerapp.data.local.dao.SleepDao
import com.example.fitnesstrackerapp.data.local.entity.SleepRecordEntity
import com.example.fitnesstrackerapp.domain.model.SleepRecord
import com.example.fitnesstrackerapp.domain.repository.SleepRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SleepRepositoryImpl @Inject constructor(
    private val sleepDao: SleepDao
) : SleepRepository {

    override fun getSleepRecordForDate(date: String): Flow<SleepRecord?> {
        return sleepDao.getSleepRecordForDate(date).map { it?.toDomain() }
    }

    override fun getAllSleepRecords(): Flow<List<SleepRecord>> {
        return sleepDao.getAllSleepRecords().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun insertSleepRecord(record: SleepRecord) {
        sleepDao.insertSleepRecord(SleepRecordEntity.fromDomain(record))
    }

    override suspend fun deleteSleepRecord(id: Long) {
        sleepDao.deleteSleepRecord(id)
    }
}
