package com.kidtimesafe.ui.parent.records

import androidx.lifecycle.ViewModel
import com.kidtimesafe.data.db.dao.RecordDao
import com.kidtimesafe.data.db.entity.QuizRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class RecordsViewModel @Inject constructor(
    private val recordDao: RecordDao
) : ViewModel() {

    val allQuizRecords: Flow<List<QuizRecord>> = recordDao.getAllQuizRecords()
}
