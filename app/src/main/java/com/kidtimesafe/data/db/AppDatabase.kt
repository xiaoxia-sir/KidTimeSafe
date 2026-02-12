package com.kidtimesafe.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kidtimesafe.data.db.dao.ExamDao
import com.kidtimesafe.data.db.dao.QuestionDao
import com.kidtimesafe.data.db.dao.RecordDao
import com.kidtimesafe.data.db.entity.*

@Database(
    entities = [
        Question::class,
        Exam::class,
        ExamQuestion::class,
        ScoreTimeRule::class,
        WrongQuestion::class,
        QuizRecord::class,
        SessionRecord::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun questionDao(): QuestionDao
    abstract fun examDao(): ExamDao
    abstract fun recordDao(): RecordDao

    companion object {
        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "kidtimesafe.db"
            ).build()
        }
    }
}
