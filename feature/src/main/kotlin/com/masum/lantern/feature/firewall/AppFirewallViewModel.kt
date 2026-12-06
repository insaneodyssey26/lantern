package com.masum.lantern.feature.firewall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masum.lantern.domain.model.AppInfo
import com.masum.lantern.domain.repository.AppInfoRepository
import com.masum.lantern.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppFirewallViewModel @Inject constructor(
    private val appInfoRepository: AppInfoRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val isLoading = MutableStateFlow(true)

    init {
        viewModelScope.launch {
            val apps = appInfoRepository.getInstalledApps()
            installedApps.value = apps
            isLoading.value = false
        }
    }

    val uiState: StateFlow<AppFirewallUiState> = combine(
        installedApps,
        settingsRepository.getBlockedWifiApps(),
        settingsRepository.getBlockedMobileApps(),
        isLoading
    ) { apps, wifiBlocked, mobileBlocked, loading ->
        val items = apps.map { app ->
            FirewallAppItem(
                appInfo = app,
                isWifiBlocked = wifiBlocked.contains(app.packageName),
                isMobileBlocked = mobileBlocked.contains(app.packageName)
            )
        }
        AppFirewallUiState(
            apps = items,
            blockedWifiPackages = wifiBlocked,
            blockedMobilePackages = mobileBlocked,
            isLoading = loading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppFirewallUiState()
    )

    fun toggleWifiBlock(packageName: String, blocked: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAppWifiBlocked(packageName, blocked)
        }
    }

    fun toggleMobileBlock(packageName: String, blocked: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAppMobileBlocked(packageName, blocked)
        }
    }

    fun clearAllRules() {
        viewModelScope.launch {
            uiState.value.blockedWifiPackages.forEach { pkg ->
                settingsRepository.setAppWifiBlocked(pkg, false)
            }
            uiState.value.blockedMobilePackages.forEach { pkg ->
                settingsRepository.setAppMobileBlocked(pkg, false)
            }
        }
    }
}
