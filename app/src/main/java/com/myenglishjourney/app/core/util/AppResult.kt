package com.myenglishjourney.app.core.util

import kotlinx.coroutines.CancellationException

/**
 * Lightweight result wrapper used across layers for consistent error handling.
 * [Failure] never swallows [CancellationException].
 */
sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(
        val throwable: Throwable? = null,
        val message: String = throwable?.message ?: "Unexpected error"
    ) : AppResult<Nothing>
}

/** Runs [block] and converts any non-cancellation exception into [AppResult.Failure]. */
suspend inline fun <T> runCatchingResult(block: () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    AppResult.Failure(e)
}
