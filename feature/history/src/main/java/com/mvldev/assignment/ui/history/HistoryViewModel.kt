package com.mvldev.assignment.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import com.mvldev.assignment.domain.usecase.GetBooksUseCase
import com.mvldev.assignment.domain.usecase.RestoreBookingUseCase
import com.mvldev.assignment.ui.common.formatPrice
import com.mvldev.assignment.ui.common.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Screen 4 ViewModel. Loads usage history for the current calendar month via
 * [GetBooksUseCase] and computes list totals client-side.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getBooksUseCase: GetBooksUseCase,
    private val restoreBookingUseCase: RestoreBookingUseCase,
    private val tripSelectionRepository: TripSelectionRepository
) : ViewModel() {
    private val refreshRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val _navigateToMap = Channel<Unit>(Channel.BUFFERED)
    val navigateToMap: Flow<Unit> = _navigateToMap.receiveAsFlow()

    /** Loading, success with history totals, or error. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HistoryUiState> = refreshRequests
        .onStart { emit(Unit) }
        .flatMapLatest {
            flow {
                emit(HistoryUiState.Loading)
                emit(loadHistory())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = HistoryUiState.Loading
        )

    /** Cancels any in-flight request and reloads history. */
    fun retry() {
        viewModelScope.launch {
            refreshRequests.emit(Unit)
        }
    }

    /** Restores A and B from [booking] with fresh AQI, then returns to Screen 1. */
    fun onBookingSelected(booking: Booking) {
        viewModelScope.launch {
            restoreBookingUseCase(booking)
            _navigateToMap.trySend(Unit)
        }
    }

    /** Clears A/B before system back recreates Screen 1. */
    fun clearTripSelection() {
        tripSelectionRepository.clear()
    }

    private suspend fun loadHistory(): HistoryUiState {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        return when (val result = getBooksUseCase(year, month)) {
            is LoadResult.Success -> {
                val books = result.data
                HistoryUiState.Success(
                    books = books,
                    totalCount = books.size,
                    formattedTotalPrice = formatPrice(books.sumOf { it.price })
                )
            }
            is LoadResult.Error -> HistoryUiState.Error(result.reason.toMessageRes())
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
