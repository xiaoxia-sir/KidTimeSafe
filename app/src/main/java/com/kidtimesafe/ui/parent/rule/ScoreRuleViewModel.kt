package com.kidtimesafe.ui.parent.rule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.db.dao.ExamDao
import com.kidtimesafe.data.db.entity.ScoreTimeRule
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScoreRuleViewModel @Inject constructor(
    private val examDao: ExamDao
) : ViewModel() {

    private val _rules = MutableStateFlow<List<ScoreTimeRule>>(emptyList())
    val rules: StateFlow<List<ScoreTimeRule>> = _rules.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        loadGlobalRules()
    }

    private fun loadGlobalRules() {
        viewModelScope.launch {
            val existing = examDao.getGlobalScoreTimeRules()
            _rules.value = existing.ifEmpty {
                // 默认规则
                listOf(
                    ScoreTimeRule(minScore = 0, maxScore = 59, rewardMinutes = 0),
                    ScoreTimeRule(minScore = 60, maxScore = 79, rewardMinutes = 15),
                    ScoreTimeRule(minScore = 80, maxScore = 89, rewardMinutes = 30),
                    ScoreTimeRule(minScore = 90, maxScore = 100, rewardMinutes = 60)
                )
            }
        }
    }

    fun updateRule(index: Int, minScore: Int, maxScore: Int, minutes: Int) {
        _rules.update { list ->
            list.mapIndexed { i, rule ->
                if (i == index) rule.copy(minScore = minScore, maxScore = maxScore, rewardMinutes = minutes)
                else rule
            }
        }
    }

    fun addRule() {
        _rules.update { it + ScoreTimeRule(minScore = 0, maxScore = 100, rewardMinutes = 30) }
    }

    fun removeRule(index: Int) {
        _rules.update { it.filterIndexed { i, _ -> i != index } }
    }

    fun save() {
        viewModelScope.launch {
            // 先删除旧的全局规则（examId IS NULL）
            val oldRules = examDao.getGlobalScoreTimeRules()
            oldRules.forEach { examDao.deleteScoreTimeRule(it) }
            // 插入新规则
            examDao.insertScoreTimeRules(_rules.value.map { it.copy(id = 0, examId = null) })
            _saved.value = true
        }
    }
}
