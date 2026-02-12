package com.kidtimesafe.ui.parent.exam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.data.db.dao.ExamDao
import com.kidtimesafe.data.db.entity.Exam
import com.kidtimesafe.data.db.entity.ExamQuestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExamViewModel @Inject constructor(
    private val examDao: ExamDao,
    private val appSettings: AppSettings
) : ViewModel() {

    val exams: StateFlow<List<Exam>> = examDao.getAllExams()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeExamId: StateFlow<Long> = appSettings.activeExamId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    // ===== 试卷列表操作 =====
    fun createExam(title: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = examDao.insertExam(Exam(title = title, totalScore = 100))
            onCreated(id)
        }
    }

    fun deleteExam(exam: Exam) {
        viewModelScope.launch { examDao.deleteExam(exam) }
    }

    fun setActiveExam(examId: Long) {
        viewModelScope.launch {
            examDao.setActiveExam(examId)
            appSettings.setActiveExamId(examId)
        }
    }

    // ===== 试卷编辑 =====
    private val _currentExam = MutableStateFlow<Exam?>(null)
    val currentExam: StateFlow<Exam?> = _currentExam.asStateFlow()

    private val _examQuestions = MutableStateFlow<List<ExamQuestion>>(emptyList())
    val examQuestions: StateFlow<List<ExamQuestion>> = _examQuestions.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun loadExam(examId: Long) {
        viewModelScope.launch {
            _currentExam.value = examDao.getExamById(examId)
            _examQuestions.value = examDao.getExamQuestions(examId)
        }
    }

    fun updateExamTitle(title: String) {
        _currentExam.update { it?.copy(title = title) }
    }

    fun updateExamTotalScore(score: Int) {
        _currentExam.update { it?.copy(totalScore = score) }
    }

    fun addQuestion(content: String, type: String, options: String, answer: String, score: Int) {
        val examId = _currentExam.value?.id ?: return
        _examQuestions.update { list ->
            list + ExamQuestion(
                examId = examId,
                content = content,
                type = type,
                options = options,
                answer = answer,
                score = score,
                sortOrder = list.size
            )
        }
    }

    fun removeQuestion(index: Int) {
        _examQuestions.update { list ->
            list.filterIndexed { i, _ -> i != index }
                .mapIndexed { i, q -> q.copy(sortOrder = i) }
        }
    }

    fun saveExam() {
        viewModelScope.launch {
            val exam = _currentExam.value ?: return@launch
            examDao.updateExam(exam)
            examDao.deleteExamQuestionsByExamId(exam.id)
            examDao.insertExamQuestions(_examQuestions.value)
            _saved.value = true
        }
    }
}
