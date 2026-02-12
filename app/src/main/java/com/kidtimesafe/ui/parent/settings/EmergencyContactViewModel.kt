package com.kidtimesafe.ui.parent.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.datastore.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmergencyContactViewModel @Inject constructor(
    private val appSettings: AppSettings
) : ViewModel() {

    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        viewModelScope.launch {
            _phone.value = appSettings.emergencyContact.first()
        }
    }

    fun setPhone(p: String) { _phone.value = p }

    fun save() {
        viewModelScope.launch {
            appSettings.setEmergencyContact(_phone.value)
            _saved.value = true
        }
    }
}
