package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.repository.BookingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** Reads the latest `POST /books` response stored for Screen 3. */
class GetLatestBookingUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    operator fun invoke(): Booking? = bookingRepository.latest.value

    fun observe(): StateFlow<Booking?> = bookingRepository.latest
}
