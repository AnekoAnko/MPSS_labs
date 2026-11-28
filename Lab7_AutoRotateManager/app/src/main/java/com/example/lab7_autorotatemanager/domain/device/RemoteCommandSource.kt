package com.example.lab7_autorotatemanager.domain.device

import com.example.lab7_autorotatemanager.domain.model.ControlCommand
import com.example.lab7_autorotatemanager.domain.model.RemoteConnection
import com.example.lab7_autorotatemanager.domain.model.RemoteMode

/**
 * Source of cloud commands: FirebaseCommandSource (SDK) or RestStreamCommandSource (SSE).
 * Callbacks may arrive on a background thread.
 */
interface RemoteCommandSource {
    val mode: RemoteMode

    fun start(
        onCommand: (command: ControlCommand, raw: String) -> Unit,
        onConnection: (state: RemoteConnection, details: String?) -> Unit
    )

    fun stop()
}
