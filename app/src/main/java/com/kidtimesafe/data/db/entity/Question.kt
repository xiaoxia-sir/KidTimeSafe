package com.kidtimesafe.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,        // math / chinese / english
    val ageGroup: String,    // 3-6 / 7-9 / 10-12
    val difficulty: String,  // basic / advanced
    val content: String,
    val options: String,     // JSON 数组
    val answer: String,
    val imageRes: Int? = null,
    val source: String = "preset" // preset / custom
)
