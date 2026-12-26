package com.mvldev.assignment.ui.common

import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.domain.error.FailureReason

/** Maps a domain [FailureReason] to a user-visible string resource. */
fun FailureReason.toMessageRes(): Int = when (this) {
    FailureReason.NETWORK -> R.string.error_network
    FailureReason.NOT_FOUND -> R.string.error_not_found
    FailureReason.UNKNOWN -> R.string.error_unknown
}
