package com.kidtimesafe.data.db.dao

import androidx.room.*
import com.kidtimesafe.data.db.entity.Question
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Query("SELECT * FROM questions WHERE ageGroup = :ageGroup AND difficulty = :difficulty AND type IN (:types) ORDER BY RANDOM() LIMIT :count")
    suspend fun getRandomQuestions(ageGroup: String, difficulty: String, types: List<String>, count: Int): List<Question>

    @Query("SELECT * FROM questions WHERE source = :source")
    fun getQuestionsBySource(source: String): Flow<List<Question>>

    @Query("SELECT * FROM questions")
    fun getAllQuestions(): Flow<List<Question>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: Question): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<Question>)

    @Update
    suspend fun update(question: Question)

    @Delete
    suspend fun delete(question: Question)

    @Query("DELETE FROM questions WHERE source = 'preset'")
    suspend fun deleteAllPreset()
}
