package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.testing.FakeBookingRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [GetBooksUseCase] using [FakeBookingRepository]. */
class GetBooksUseCaseTest {
    private val repository = FakeBookingRepository()
    private val useCase = GetBooksUseCase(repository)

    @Test
    fun `returns books from repository`() = runTest {
        val booking = sampleBooking(price = 10000.0)
        repository.books = listOf(booking)

        val result = useCase(year = 2026, month = 9)

        assertEquals(LoadResult.Success(listOf(booking)), result)
        assertEquals(2026, repository.lastYear)
        assertEquals(9, repository.lastMonth)
    }

    @Test
    fun `maps data exceptions to load errors`() = runTest {
        repository.error = DataException(FailureReason.NETWORK)

        val result = useCase(year = 2026, month = 9)

        assertEquals(LoadResult.Error(FailureReason.NETWORK), result)
    }
}

private fun sampleBooking(price: Double) = Booking(
    pointA = BookedLocation(36.564, 127.001, 30, "Seoul A Location", null),
    pointB = BookedLocation(36.567, 127.0, 40, "Seoul B Location", null),
    price = price
)
