package com.precept.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.precept.app.data.model.RecordEntity

@Database(entities = [RecordEntity::class], version = 1, exportSchema = false)
abstract class PreceptDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
}
