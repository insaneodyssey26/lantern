package com.masum.lantern.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getThemeMode(): Flow<String>
    fun getThemeModeSync(): String
    suspend fun setThemeMode(mode: String)

    fun getColorTheme(): Flow<String>
    fun getColorThemeSync(): String
    suspend fun setColorTheme(theme: String)

    fun getUpstreamDns(): Flow<String>
    fun getUpstreamDnsSync(): String
    suspend fun setUpstreamDns(dns: String)

    fun getDnsProtocol(): Flow<String>
    fun getDnsProtocolSync(): String
    suspend fun setDnsProtocol(protocol: String)

    fun getMaxAgeDays(): Flow<Int>
    suspend fun setMaxAgeDays(days: Int)

    fun getMaxRows(): Flow<Int>
    suspend fun setMaxRows(rows: Int)

    fun isBlockingEnabled(): Flow<Boolean>
    suspend fun setBlockingEnabled(enabled: Boolean)

    fun isPureBlack(): Flow<Boolean>
    fun isPureBlackSync(): Boolean
    suspend fun setPureBlack(enabled: Boolean)

    fun isUseSystemFont(): Flow<Boolean>
    fun isUseSystemFontSync(): Boolean
    suspend fun setUseSystemFont(useSystem: Boolean)

    fun getFontScale(): Flow<Float>
    fun getFontScaleSync(): Float
    suspend fun setFontScale(scale: Float)

    fun getBypassedApps(): Flow<Set<String>>
    suspend fun setAppBypassed(packageName: String, bypassed: Boolean)

    fun getBlockedWifiApps(): Flow<Set<String>>
    fun getBlockedWifiAppsSync(): Set<String>
    suspend fun setAppWifiBlocked(packageName: String, blocked: Boolean)

    fun getBlockedMobileApps(): Flow<Set<String>>
    fun getBlockedMobileAppsSync(): Set<String>
    suspend fun setAppMobileBlocked(packageName: String, blocked: Boolean)

    fun getUserAllowedDomains(): Flow<Set<String>>
    fun getUserAllowedDomainsSync(): Set<String>
    suspend fun setUserDomainAllowed(domain: String, allowed: Boolean)

    fun getUserBlockedDomains(): Flow<Set<String>>
    fun getUserBlockedDomainsSync(): Set<String>
    suspend fun setUserDomainBlocked(domain: String, blocked: Boolean)

    fun isOnboardingCompleted(): Flow<Boolean>
    fun isOnboardingCompletedSync(): Boolean
    suspend fun setOnboardingCompleted(completed: Boolean)

    fun isFeatureGuideCompleted(): Flow<Boolean>
    fun isFeatureGuideCompletedSync(): Boolean
    suspend fun setFeatureGuideCompleted(completed: Boolean)

    fun getHomeCardOrder(): Flow<List<String>>
    suspend fun setHomeCardOrder(order: List<String>)

    fun getLastSeenVersionCode(): Flow<Int>
    fun getLastSeenVersionCodeSync(): Int
    suspend fun setLastSeenVersionCode(code: Int)
}
