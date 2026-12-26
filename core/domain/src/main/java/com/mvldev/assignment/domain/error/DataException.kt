package com.mvldev.assignment.domain.error

/**
 * Domain exception thrown by the data layer. Use cases catch this instead of
 * Retrofit/OkHttp types so business logic stays independent of the HTTP stack.
 *
 * @property reason categorized failure for UI mapping
 */
class DataException(
    val reason: FailureReason,
    cause: Throwable? = null
) : Exception(reason.name, cause)
