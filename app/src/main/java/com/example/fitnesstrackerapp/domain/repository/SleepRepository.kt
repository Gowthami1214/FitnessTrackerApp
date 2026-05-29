package com.example.fitnesstrackerapp.domain.repository

import com.example.fitnesstrackerapp.domain.model.SleepRecord
import kotlinx.coroutines.flow.Flow

interface SleepRepository {
    fun getSleepRecordForDate(date: String): Flow<SleepRecord?>
    fun getAllSleepRecords(): Flow<List<SleepRecord>>
    suspend fun insertSleepRecord(record: SleepRecord)
    suspend fun deleteSleepRecord(id: Long)
}
