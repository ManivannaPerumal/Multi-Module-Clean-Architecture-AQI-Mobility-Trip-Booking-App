package com.mvldev.assignment.data.remote

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import retrofit2.HttpException
import java.io.IOException

/**
 * Maps HTTP/IO failures to [DataException] so repositories never leak Retrofit types
 * into the domain layer.
 */
fun Throwable.toDataException(): DataException = when (this) {
    is DataException -> this
    is HttpException -> DataException(
        reason = if (code() == HTTP_NOT_FOUND) {
            FailureReason.NOT_FOUND
        } else {
            FailureReason.NETWORK
        },
        cause = this
    )
    is IOException -> DataException(FailureReason.NETWORK, this)
    else -> DataException(FailureReason.UNKNOWN, this)
}

private const val HTTP_NOT_FOUND = 404
