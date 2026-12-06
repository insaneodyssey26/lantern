package com.masum.lantern.vpn.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities

enum class NetworkType {
    WIFI,
    CELLULAR,
    OTHER
}

class NetworkMonitor(context: Context) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    @Volatile
    var currentType: NetworkType = resolveCurrentNetworkType()
        private set

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            currentType = resolveCurrentNetworkType()
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            currentType = mapCapabilities(capabilities)
        }

        override fun onLost(network: Network) {
            currentType = resolveCurrentNetworkType()
        }
    }

    fun start() {
        currentType = resolveCurrentNetworkType()
        runCatching { connectivityManager.registerDefaultNetworkCallback(callback) }
    }

    fun stop() {
        runCatching { connectivityManager.unregisterNetworkCallback(callback) }
    }

    private fun resolveCurrentNetworkType(): NetworkType {
        val active = connectivityManager.activeNetwork ?: return NetworkType.OTHER
        val caps = connectivityManager.getNetworkCapabilities(active) ?: return NetworkType.OTHER
        return mapCapabilities(caps)
    }

    private fun mapCapabilities(caps: NetworkCapabilities): NetworkType = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
        else -> NetworkType.OTHER
    }
}
