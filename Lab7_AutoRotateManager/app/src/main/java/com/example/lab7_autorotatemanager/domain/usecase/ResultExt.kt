package com.example.lab7_autorotatemanager.domain.usecase

import kotlinx.coroutines.CancellationException

/** Like runCatching, but never swallows coroutine cancellation. */
inline fun <T> runCatchingNonCancel(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
