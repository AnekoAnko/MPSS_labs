package com.example.lab7_autorotatemanager.presentation.common

import com.example.lab7_autorotatemanager.domain.model.BusinessException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Texts shown to the user instead of raw exception messages. */
object UserMessages {
    /** Shown for any technical error (bad JSON, DB failure, HTTP 5xx…); details go to Logcat. */
    const val GENERIC = "Something went wrong"
    const val NO_CONNECTION = "Немає зв'язку з сервером"
}

/**
 * Converts an exception into text for a snackbar or a status line.
 * Business errors keep their message; connectivity problems get a friendly text;
 * everything else becomes [UserMessages.GENERIC]. The original is always logged by the caller.
 */
fun Throwable.toUserMessage(): String = when (this) {
    is BusinessException -> message ?: UserMessages.GENERIC
    is UnknownHostException, is ConnectException, is SocketTimeoutException -> UserMessages.NO_CONNECTION
    is IOException -> if (cause is UnknownHostException) UserMessages.NO_CONNECTION else UserMessages.GENERIC
    else -> UserMessages.GENERIC
}
