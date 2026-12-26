package com.mvldev.assignment.ui.booking

import androidx.compose.runtime.Immutable
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.ui.common.formatPrice

/** UI state for Screen 3. [booking] is the latest `POST /books` response. */
@Immutable
data class BookingUiState(
    val booking: Booking? = null
) {
    val formattedPrice: String
        get() = booking?.price?.let(::formatPrice).orEmpty()
}
