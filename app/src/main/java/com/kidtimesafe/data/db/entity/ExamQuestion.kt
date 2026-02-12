package com.kidtimesafe.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exam_questions",
    foreignKeys = [
        ForeignKey(
            entity = Exam::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("examId")]
)
data class ExamQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examId: Long,
    val content: String,
    val type: String,        // math / chinese / english
    val options: String,     // JSON 数组
    val answer: String,
    val score: Int,
    val imageRes: Int? = null,
    val sortOrder: Int = 0
)
