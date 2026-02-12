package com.kidtimesafe.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exams")
data class Exam(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val totalScore: Int,
    val source: String = "custom", // preset / custom / imported
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = false
)
