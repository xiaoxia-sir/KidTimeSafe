package com.kidtimesafe.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.datastore.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val appSettings: AppSettings
) : ViewModel() {

    fun completeSetup() {
        viewModelScope.launch {
            appSettings.setSetupComplete(true)
        }
    }
}
