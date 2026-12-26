package com.mvldev.assignment.domain.error

/** Why a data load failed. Presentation maps this to a string resource. */
enum class FailureReason {
    /** Connectivity problem or non-404 HTTP error. */
    NETWORK,

    /** Requested place does not exist. */
    NOT_FOUND,

    /** Unexpected failure that is not network or not-found. */
    UNKNOWN
}
