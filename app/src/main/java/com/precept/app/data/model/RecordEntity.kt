package com.precept.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String,
    val timestamp: Long,
    val date: String,
    val note: String = "",
    val createdAt: Long,
    val updatedAt: Long
)
