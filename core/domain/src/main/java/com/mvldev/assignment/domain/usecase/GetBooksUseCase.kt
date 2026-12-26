package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.repository.BookingRepository
import javax.inject.Inject

/**
 * Loads monthly usage history via `GET /books` and converts repository
 * failures into [LoadResult]. ViewModels should call this instead of talking
 * to [BookingRepository] directly.
 */
class GetBooksUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    /**
     * @param year calendar year
     * @param month calendar month, 1–12
     * @return success with the full list, or a categorized [LoadResult.Error]
     */
    suspend operator fun invoke(year: Int, month: Int): LoadResult<List<Booking>> = try {
        LoadResult.Success(bookingRepository.getBooks(year, month))
    } catch (exception: DataException) {
        LoadResult.Error(exception.reason)
    } catch (_: Exception) {
        LoadResult.Error(FailureReason.UNKNOWN)
    }
}
