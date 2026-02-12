package com.kidtimesafe.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wrong_questions")
data class WrongQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionContent: String,
    val questionOptions: String,  // JSON
    val correctAnswer: String,
    val childAnswer: String,
    val questionType: String,
    val sourceType: String,      // quiz / exam
    val timestamp: Long = System.currentTimeMillis()
)
