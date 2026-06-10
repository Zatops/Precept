package com.precept.app.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.precept.app.data.model.RecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Query("SELECT * FROM records WHERE date = :date ORDER BY timestamp DESC")
    fun getRecordsByDate(date: String): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, timestamp ASC")
    fun getRecordsByDateRange(startDate: String, endDate: String): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records ORDER BY date ASC")
    fun getAllRecords(): Flow<List<RecordEntity>>

    @Query("SELECT date FROM records WHERE eventType IN ('RELAPSE', 'PORNO') ORDER BY date DESC LIMIT 1")
    suspend fun getLastRelapseDate(): String?

    @Query("SELECT DISTINCT date FROM records ORDER BY date ASC")
    fun getAllRecordedDates(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM records WHERE date BETWEEN :startDate AND :endDate")
    fun getRecordsCountByDateRange(startDate: String, endDate: String): Flow<Int>

    @Insert
    suspend fun insert(record: RecordEntity): Long

    @Insert
    suspend fun insertAll(records: List<RecordEntity>)

    @Update
    suspend fun update(record: RecordEntity)

    @Delete
    suspend fun delete(record: RecordEntity)

    @Query("DELETE FROM records")
    suspend fun deleteAll()
}
