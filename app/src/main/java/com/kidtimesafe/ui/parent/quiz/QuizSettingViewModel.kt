package com.kidtimesafe.ui.parent.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.datastore.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizSettingViewModel @Inject constructor(
    private val appSettings: AppSettings
) : ViewModel() {

    private val _unlockMode = MutableStateFlow("quiz")
    val unlockMode: StateFlow<String> = _unlockMode.asStateFlow()

    private val _ageGroup = MutableStateFlow("7-9")
    val ageGroup: StateFlow<String> = _ageGroup.asStateFlow()

    private val _questionTypes = MutableStateFlow(setOf("math"))
    val questionTypes: StateFlow<Set<String>> = _questionTypes.asStateFlow()

    private val _questionCount = MutableStateFlow(5)
    val questionCount: StateFlow<Int> = _questionCount.asStateFlow()

    private val _difficulty = MutableStateFlow("basic")
    val difficulty: StateFlow<String> = _difficulty.asStateFlow()

    private val _quizFixedMinutes = MutableStateFlow(30)
    val quizFixedMinutes: StateFlow<Int> = _quizFixedMinutes.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        viewModelScope.launch {
            _unlockMode.value = appSettings.unlockMode.first()
            _ageGroup.value = appSettings.ageGroup.first()
            _questionTypes.value = appSettings.questionTypes.first()
            _questionCount.value = appSettings.questionCount.first()
            _difficulty.value = appSettings.difficulty.first()
            _quizFixedMinutes.value = appSettings.quizFixedMinutes.first()
        }
    }

    fun setUnlockMode(mode: String) { _unlockMode.value = mode }
    fun setAgeGroup(age: String) { _ageGroup.value = age }
    fun setDifficulty(d: String) { _difficulty.value = d }
    fun setQuestionCount(c: Int) { _questionCount.value = c }
    fun setQuizFixedMinutes(m: Int) { _quizFixedMinutes.value = m }

    fun toggleQuestionType(type: String) {
        _questionTypes.update { current ->
            if (current.contains(type)) {
                if (current.size > 1) current - type else current // 至少保留一种
            } else current + type
        }
    }

    fun save() {
        viewModelScope.launch {
            appSettings.setUnlockMode(_unlockMode.value)
            appSettings.saveQuizSettings(
                ageGroup = _ageGroup.value,
                types = _questionTypes.value,
                count = _questionCount.value,
                difficulty = _difficulty.value,
                minutes = _quizFixedMinutes.value
            )
            _saved.value = true
        }
    }
}
