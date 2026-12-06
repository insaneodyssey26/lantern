package com.masum.lantern.feature.firewall

import com.masum.lantern.domain.model.AppInfo

data class AppFirewallUiState(
    val apps: List<FirewallAppItem> = emptyList(),
    val blockedWifiPackages: Set<String> = emptySet(),
    val blockedMobilePackages: Set<String> = emptySet(),
    val isLoading: Boolean = true,
)

data class FirewallAppItem(
    val appInfo: AppInfo,
    val isWifiBlocked: Boolean,
    val isMobileBlocked: Boolean,
)
