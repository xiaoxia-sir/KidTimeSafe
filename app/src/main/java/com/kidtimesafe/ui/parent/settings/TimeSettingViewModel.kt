package com.kidtimesafe.ui.parent.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.datastore.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimeSettingViewModel @Inject constructor(
    private val appSettings: AppSettings
) : ViewModel() {

    private val _dailyLimitMinutes = MutableStateFlow(120)
    val dailyLimitMinutes: StateFlow<Int> = _dailyLimitMinutes.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        viewModelScope.launch {
            _dailyLimitMinutes.value = appSettings.dailyLimitMinutes.first()
        }
    }

    fun setDailyLimit(minutes: Int) { _dailyLimitMinutes.value = minutes }

    fun save() {
        viewModelScope.launch {
            appSettings.setDailyLimitMinutes(_dailyLimitMinutes.value)
            _saved.value = true
        }
    }
}
