package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.repository.BookingRepository
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import javax.inject.Inject

/**
 * Posts A and B to `POST /books` and returns the mocked booking (including price).
 */
class BookTripUseCase @Inject constructor(
    private val tripSelectionRepository: TripSelectionRepository,
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(): LoadResult<Booking> {
        val pointA = tripSelectionRepository.get(LocationSlot.A)
            ?: return LoadResult.Error(FailureReason.NOT_FOUND)
        val pointB = tripSelectionRepository.get(LocationSlot.B)
            ?: return LoadResult.Error(FailureReason.NOT_FOUND)
        return try {
            LoadResult.Success(bookingRepository.create(pointA, pointB))
        } catch (exception: DataException) {
            LoadResult.Error(exception.reason)
        } catch (_: Exception) {
            LoadResult.Error(FailureReason.UNKNOWN)
        }
    }
}
