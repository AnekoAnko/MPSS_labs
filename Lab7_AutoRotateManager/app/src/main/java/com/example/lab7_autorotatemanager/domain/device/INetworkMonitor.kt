package com.example.lab7_autorotatemanager.domain.device

import kotlinx.coroutines.flow.StateFlow

/** Tracks internet availability. start()/stop() are idempotent. */
interface INetworkMonitor {
    val isOnline: StateFlow<Boolean>
    fun start()
    fun stop()
}
