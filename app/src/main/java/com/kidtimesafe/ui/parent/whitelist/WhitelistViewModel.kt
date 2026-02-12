package com.kidtimesafe.ui.parent.whitelist

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidtimesafe.data.datastore.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppItem(
    val packageName: String,
    val appName: String,
    val isSelected: Boolean = false
)

@HiltViewModel
class WhitelistViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appSettings: AppSettings
) : ViewModel() {

    private val _apps = MutableStateFlow<List<AppItem>>(emptyList())
    val apps: StateFlow<List<AppItem>> = _apps.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredApps: StateFlow<List<AppItem>> = combine(_apps, _searchQuery) { apps, query ->
        if (query.isBlank()) apps
        else apps.filter { it.appName.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        loadApps()
    }

    private fun loadApps() {
        viewModelScope.launch {
            val pm = context.packageManager
            val whitelist = appSettings.whitelistPackages.first()
            val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 } // 排除系统APP
                .filter { it.packageName != context.packageName } // 排除自己
                .filter { pm.getLaunchIntentForPackage(it.packageName) != null } // 必须有启动入口
                .map { appInfo ->
                    AppItem(
                        packageName = appInfo.packageName,
                        appName = appInfo.loadLabel(pm).toString(),
                        isSelected = whitelist.contains(appInfo.packageName)
                    )
                }
                .sortedWith(compareByDescending<AppItem> { it.isSelected }.thenBy { it.appName })

            _apps.value = installedApps
        }
    }

    fun toggleApp(packageName: String) {
        _apps.update { list ->
            list.map {
                if (it.packageName == packageName) it.copy(isSelected = !it.isSelected) else it
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun save() {
        viewModelScope.launch {
            val selected = _apps.value.filter { it.isSelected }.map { it.packageName }.toSet()
            appSettings.saveWhitelistPackages(selected)
            _saved.value = true
        }
    }

    fun getSelectedCount(): Int = _apps.value.count { it.isSelected }
}
