package com.kidtimesafe.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session_records")
data class SessionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long = 0,
    val allowedMinutes: Int,
    val actualMinutes: Int = 0,
    val appsUsed: String = "[]" // JSON: [{"pkg":"com.xxx","minutes":5}]
)
