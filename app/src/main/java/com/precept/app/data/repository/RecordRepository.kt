package com.precept.app.data.repository

import com.precept.app.data.local.database.RecordDao
import com.precept.app.data.model.RecordEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordRepository @Inject constructor(
    private val recordDao: RecordDao
) {
    fun getRecordsByDate(date: String): Flow<List<RecordEntity>> =
        recordDao.getRecordsByDate(date)

    fun getRecordsByDateRange(startDate: String, endDate: String): Flow<List<RecordEntity>> =
        recordDao.getRecordsByDateRange(startDate, endDate)

    fun getAllRecords(): Flow<List<RecordEntity>> =
        recordDao.getAllRecords()

    suspend fun getLastRelapseDate(): String? =
        recordDao.getLastRelapseDate()

    fun getAllRecordedDates(): Flow<List<String>> =
        recordDao.getAllRecordedDates()

    fun getRecordsCountByDateRange(startDate: String, endDate: String): Flow<Int> =
        recordDao.getRecordsCountByDateRange(startDate, endDate)

    suspend fun insert(record: RecordEntity): Long =
        recordDao.insert(record)

    suspend fun insertAll(records: List<RecordEntity>) =
        recordDao.insertAll(records)

    suspend fun update(record: RecordEntity) =
        recordDao.update(record)

    suspend fun delete(record: RecordEntity) =
        recordDao.delete(record)

    suspend fun deleteAll() =
        recordDao.deleteAll()

    suspend fun getRecordsAsList(): List<RecordEntity> =
        recordDao.getAllRecords().first()
}
