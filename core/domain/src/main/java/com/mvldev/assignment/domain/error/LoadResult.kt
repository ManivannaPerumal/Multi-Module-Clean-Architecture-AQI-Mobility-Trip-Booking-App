package com.mvldev.assignment.domain.error

/**
 * Outcome of a use case. ViewModels map this to UI state; they do not contain
 * retry policy or repository calls beyond invoking the use case.
 */
sealed interface LoadResult<out T> {
    /** Successful load. */
    data class Success<T>(val data: T) : LoadResult<T>

    /** Failed load; [reason] is mapped to UI copy in the presentation layer. */
    data class Error(val reason: FailureReason) : LoadResult<Nothing>
}
