package com.kidtimesafe.data.db.dao

import androidx.room.*
import com.kidtimesafe.data.db.entity.Exam
import com.kidtimesafe.data.db.entity.ExamQuestion
import com.kidtimesafe.data.db.entity.ScoreTimeRule
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {

    // Exam
    @Query("SELECT * FROM exams ORDER BY createdAt DESC")
    fun getAllExams(): Flow<List<Exam>>

    @Query("SELECT * FROM exams WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveExam(): Exam?

    @Query("SELECT * FROM exams WHERE id = :examId")
    suspend fun getExamById(examId: Long): Exam?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: Exam): Long

    @Update
    suspend fun updateExam(exam: Exam)

    @Delete
    suspend fun deleteExam(exam: Exam)

    @Query("UPDATE exams SET isActive = 0")
    suspend fun deactivateAllExams()

    @Transaction
    suspend fun setActiveExam(examId: Long) {
        deactivateAllExams()
        getExamById(examId)?.let {
            updateExam(it.copy(isActive = true))
        }
    }

    // ExamQuestion
    @Query("SELECT * FROM exam_questions WHERE examId = :examId ORDER BY sortOrder ASC")
    suspend fun getExamQuestions(examId: Long): List<ExamQuestion>

    @Query("SELECT * FROM exam_questions WHERE examId = :examId ORDER BY sortOrder ASC")
    fun getExamQuestionsFlow(examId: Long): Flow<List<ExamQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamQuestion(question: ExamQuestion): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamQuestions(questions: List<ExamQuestion>)

    @Update
    suspend fun updateExamQuestion(question: ExamQuestion)

    @Delete
    suspend fun deleteExamQuestion(question: ExamQuestion)

    @Query("DELETE FROM exam_questions WHERE examId = :examId")
    suspend fun deleteExamQuestionsByExamId(examId: Long)

    // ScoreTimeRule
    @Query("SELECT * FROM score_time_rules WHERE examId = :examId ORDER BY minScore ASC")
    suspend fun getScoreTimeRules(examId: Long): List<ScoreTimeRule>

    @Query("SELECT * FROM score_time_rules WHERE examId IS NULL ORDER BY minScore ASC")
    suspend fun getGlobalScoreTimeRules(): List<ScoreTimeRule>

    @Query("SELECT * FROM score_time_rules WHERE examId = :examId ORDER BY minScore ASC")
    fun getScoreTimeRulesFlow(examId: Long): Flow<List<ScoreTimeRule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScoreTimeRule(rule: ScoreTimeRule): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScoreTimeRules(rules: List<ScoreTimeRule>)

    @Delete
    suspend fun deleteScoreTimeRule(rule: ScoreTimeRule)

    @Query("DELETE FROM score_time_rules WHERE examId = :examId")
    suspend fun deleteScoreTimeRulesByExamId(examId: Long)
}
