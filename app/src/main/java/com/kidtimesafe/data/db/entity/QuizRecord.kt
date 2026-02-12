package com.kidtimesafe.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_records")
data class QuizRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,            // quiz / exam
    val examId: Long? = null,
    val totalQuestions: Int,
    val correctCount: Int,
    val totalScore: Int? = null,
    val earnedScore: Int? = null,
    val rewardMinutes: Int,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)
