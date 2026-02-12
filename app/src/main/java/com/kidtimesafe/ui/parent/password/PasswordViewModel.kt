package com.kidtimesafe.ui.parent.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.util.CryptoUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PasswordViewModel @Inject constructor(
    private val appSettings: AppSettings
) : ViewModel() {

    private val _uiState = MutableStateFlow(PasswordUiState())
    val uiState: StateFlow<PasswordUiState> = _uiState.asStateFlow()

    val failedAttempts = appSettings.failedAttempts
    val lockUntil = appSettings.lockUntil

    fun setPassword(pin: String) {
        viewModelScope.launch {
            val salt = CryptoUtil.generateSalt()
            val hash = CryptoUtil.hashPin(pin, salt)
            appSettings.saveParentPin(hash, salt)
            _uiState.update { it.copy(isSuccess = true) }
        }
    }

    fun verifyPassword(pin: String) {
        viewModelScope.launch {
            val hash = appSettings.parentPinHash.first()
            val salt = appSettings.parentPinSalt.first()

            if (hash.isEmpty() || salt.isEmpty()) {
                _uiState.update { it.copy(error = "密码未设置") }
                return@launch
            }

            if (CryptoUtil.verifyPin(pin, salt, hash)) {
                appSettings.resetFailedAttempts()
                _uiState.update { it.copy(isSuccess = true) }
            } else {
                appSettings.recordFailedAttempt()
                val attempts = appSettings.failedAttempts.first()
                _uiState.update {
                    it.copy(
                        error = if (attempts >= 5) "错误次数过多，已锁定10分钟"
                               else "密码错误，还剩${5 - attempts}次机会"
                    )
                }
            }
        }
    }

    fun changePassword(oldPin: String, newPin: String, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val hash = appSettings.parentPinHash.first()
            val salt = appSettings.parentPinSalt.first()

            if (hash.isEmpty() || salt.isEmpty()) {
                callback(false, "密码未设置")
                return@launch
            }

            if (!CryptoUtil.verifyPin(oldPin, salt, hash)) {
                callback(false, "当前密码错误")
                return@launch
            }

            val newSalt = CryptoUtil.generateSalt()
            val newHash = CryptoUtil.hashPin(newPin, newSalt)
            appSettings.saveParentPin(newHash, newSalt)
            callback(true, null)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

data class PasswordUiState(
    val isSuccess: Boolean = false,
    val error: String? = null
)
