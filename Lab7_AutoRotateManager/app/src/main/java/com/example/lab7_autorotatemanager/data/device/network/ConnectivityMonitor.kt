package com.example.lab7_autorotatemanager.data.device.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.example.lab7_autorotatemanager.domain.device.INetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** [INetworkMonitor] backed by ConnectivityManager.NetworkCallback. */
class ConnectivityMonitor(context: Context) : INetworkMonitor {

    private val cm = context.getSystemService(ConnectivityManager::class.java)
    private var registered = false

    private val _isOnline = MutableStateFlow(checkNow())
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            _isOnline.value = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }

        override fun onLost(network: Network) {
            _isOnline.value = false
        }
    }

    override fun start() {
        if (registered) return
        _isOnline.value = checkNow()   // the network may have changed while unregistered
        cm.registerDefaultNetworkCallback(callback)
        registered = true
    }

    override fun stop() {
        if (!registered) return
        cm.unregisterNetworkCallback(callback)
        registered = false
    }

    private fun checkNow(): Boolean =
        cm.getNetworkCapabilities(cm.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
}
