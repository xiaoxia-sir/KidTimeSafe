package com.kidtimesafe.ui.parent.question

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.db.dao.QuestionDao
import com.kidtimesafe.data.db.entity.Question
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestionManageViewModel @Inject constructor(
    private val questionDao: QuestionDao
) : ViewModel() {

    val allQuestions: StateFlow<List<Question>> = questionDao.getAllQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filterType = MutableStateFlow<String?>(null)
    val filterType: StateFlow<String?> = _filterType.asStateFlow()

    val filteredQuestions: StateFlow<List<Question>> = combine(allQuestions, _filterType) { list, type ->
        if (type == null) list else list.filter { it.type == type }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 编辑状态
    private val _editingQuestion = MutableStateFlow<Question?>(null)
    val editingQuestion: StateFlow<Question?> = _editingQuestion.asStateFlow()

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    fun setFilterType(type: String?) { _filterType.value = type }

    fun openAddDialog() {
        _editingQuestion.value = null
        _showDialog.value = true
    }

    fun openEditDialog(question: Question) {
        _editingQuestion.value = question
        _showDialog.value = true
    }

    fun dismissDialog() {
        _showDialog.value = false
        _editingQuestion.value = null
    }

    fun saveQuestion(
        type: String,
        ageGroup: String,
        difficulty: String,
        content: String,
        options: String,
        answer: String
    ) {
        viewModelScope.launch {
            val existing = _editingQuestion.value
            if (existing != null) {
                questionDao.update(
                    existing.copy(
                        type = type, ageGroup = ageGroup, difficulty = difficulty,
                        content = content, options = options, answer = answer
                    )
                )
            } else {
                questionDao.insert(
                    Question(
                        type = type, ageGroup = ageGroup, difficulty = difficulty,
                        content = content, options = options, answer = answer,
                        source = "custom"
                    )
                )
            }
            dismissDialog()
        }
    }

    fun deleteQuestion(question: Question) {
        viewModelScope.launch { questionDao.delete(question) }
    }
}
