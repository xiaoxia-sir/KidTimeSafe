package com.kidtimesafe.data.db.dao

import androidx.room.*
import com.kidtimesafe.data.db.entity.QuizRecord
import com.kidtimesafe.data.db.entity.SessionRecord
import com.kidtimesafe.data.db.entity.WrongQuestion
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    // WrongQuestion
    @Query("SELECT * FROM wrong_questions ORDER BY timestamp DESC")
    fun getAllWrongQuestions(): Flow<List<WrongQuestion>>

    @Query("SELECT * FROM wrong_questions WHERE questionType = :type ORDER BY timestamp DESC")
    fun getWrongQuestionsByType(type: String): Flow<List<WrongQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWrongQuestion(wrongQuestion: WrongQuestion): Long

    @Delete
    suspend fun deleteWrongQuestion(wrongQuestion: WrongQuestion)

    @Query("DELETE FROM wrong_questions")
    suspend fun clearWrongQuestions()

    // QuizRecord
    @Query("SELECT * FROM quiz_records ORDER BY timestamp DESC")
    fun getAllQuizRecords(): Flow<List<QuizRecord>>

    @Query("SELECT * FROM quiz_records WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    fun getQuizRecordsByDateRange(startTime: Long, endTime: Long): Flow<List<QuizRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizRecord(record: QuizRecord): Long

    // SessionRecord
    @Query("SELECT * FROM session_records ORDER BY startTime DESC")
    fun getAllSessionRecords(): Flow<List<SessionRecord>>

    @Query("SELECT * FROM session_records WHERE startTime BETWEEN :startTime AND :endTime ORDER BY startTime DESC")
    fun getSessionRecordsByDateRange(startTime: Long, endTime: Long): Flow<List<SessionRecord>>

    @Query("SELECT SUM(actualMinutes) FROM session_records WHERE startTime >= :todayStart")
    suspend fun getTodayTotalMinutes(todayStart: Long): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionRecord(record: SessionRecord): Long

    @Update
    suspend fun updateSessionRecord(record: SessionRecord)
}
