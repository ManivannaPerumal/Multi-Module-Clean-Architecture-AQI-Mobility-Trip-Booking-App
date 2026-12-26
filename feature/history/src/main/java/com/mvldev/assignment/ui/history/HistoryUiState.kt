package com.mvldev.assignment.ui.history

import androidx.compose.runtime.Immutable
import com.mvldev.assignment.domain.model.Booking

/**
 * UI state for Screen 4 usage history. [messageRes] is a `strings.xml` id.
 */
@Immutable
sealed interface HistoryUiState {
    @Immutable
    data object Loading : HistoryUiState

    /**
     * @property books full `GET /books` list for the current month
     * @property totalCount [books] size
     * @property formattedTotalPrice sum of all [Booking.price] values
     */
    @Immutable
    data class Success(
        val books: List<Booking>,
        val totalCount: Int,
        val formattedTotalPrice: String
    ) : HistoryUiState

    /** @property messageRes `strings.xml` id for the error message */
    @Immutable
    data class Error(val messageRes: Int) : HistoryUiState
}
