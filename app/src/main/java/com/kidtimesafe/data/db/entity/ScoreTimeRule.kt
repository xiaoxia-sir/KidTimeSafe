package com.kidtimesafe.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "score_time_rules",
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
data class ScoreTimeRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examId: Long? = null, // null 则为全局规则
    val minScore: Int,
    val maxScore: Int,
    val rewardMinutes: Int
)
