package com.kidtimesafe.ui.parent.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.db.dao.RecordDao
import com.kidtimesafe.data.db.entity.WrongQuestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WrongQuestionsViewModel @Inject constructor(
    private val recordDao: RecordDao
) : ViewModel() {

    val allWrongQuestions: Flow<List<WrongQuestion>> = recordDao.getAllWrongQuestions()

    fun deleteWrongQuestion(wrongQuestion: WrongQuestion) {
        viewModelScope.launch {
            recordDao.deleteWrongQuestion(wrongQuestion)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            recordDao.clearWrongQuestions()
        }
    }
}
