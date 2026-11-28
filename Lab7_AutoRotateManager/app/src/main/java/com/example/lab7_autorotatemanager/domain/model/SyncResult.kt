package com.example.lab7_autorotatemanager.domain.model

/** Result of one syncPending() run. */
data class SyncResult(
    val sent: Int = 0,
    val lastKey: String? = null,
    val lastPayloadJson: String? = null,
    /** First upload error; null if the whole queue was sent. */
    val error: Throwable? = null
)
