package com.mvldev.assignment.ui.booking

import androidx.lifecycle.ViewModel
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import com.mvldev.assignment.domain.usecase.GetLatestBookingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Screen 3 ViewModel. Reads the stored `POST /books` response; it does not
 * call the network.
 */
@HiltViewModel
class BookingViewModel @Inject constructor(
    getLatestBookingUseCase: GetLatestBookingUseCase,
    private val tripSelectionRepository: TripSelectionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookingUiState(getLatestBookingUseCase()))
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    /** Clears A/B before system back recreates Screen 1. */
    fun clearTripSelection() {
        tripSelectionRepository.clear()
    }
}
