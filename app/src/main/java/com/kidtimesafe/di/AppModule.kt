package com.kidtimesafe.di

import android.content.Context
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.data.db.AppDatabase
import com.kidtimesafe.data.db.dao.ExamDao
import com.kidtimesafe.data.db.dao.QuestionDao
import com.kidtimesafe.data.db.dao.RecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.create(context)
    }

    @Provides
    @Singleton
    fun provideAppSettings(@ApplicationContext context: Context): AppSettings {
        return AppSettings(context)
    }

    @Provides
    fun provideQuestionDao(db: AppDatabase): QuestionDao = db.questionDao()

    @Provides
    fun provideExamDao(db: AppDatabase): ExamDao = db.examDao()

    @Provides
    fun provideRecordDao(db: AppDatabase): RecordDao = db.recordDao()
}
