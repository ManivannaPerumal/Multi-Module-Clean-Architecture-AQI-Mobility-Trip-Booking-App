package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.testing.FakeBookingRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [BookTripUseCase] using fake repositories. */
class BookTripUseCaseTest {
    private val tripSelectionRepository = FakeTripSelectionRepository()
    private val bookingRepository = FakeBookingRepository()
    private val useCase = BookTripUseCase(tripSelectionRepository, bookingRepository)

    @Test
    fun `posts both saved points and returns the booking price`() = runTest {
        tripSelectionRepository.save(LocationSlot.A, location("Seoul A", nickname = "home"))
        tripSelectionRepository.save(LocationSlot.B, location("Seoul B", nickname = "office"))

        val result = useCase()

        assertTrue(result is LoadResult.Success)
        val booking = (result as LoadResult.Success).data
        assertEquals("Seoul A", booking.pointA.name)
        assertEquals("home", booking.pointA.nickname)
        assertEquals("Seoul B", booking.pointB.name)
        assertEquals("office", booking.pointB.nickname)
        assertEquals(100.0, booking.price, 0.0)
        assertEquals(booking, bookingRepository.latest.value)
    }

    @Test
    fun `returns not found when A is missing`() = runTest {
        tripSelectionRepository.save(LocationSlot.B, location("Seoul B"))

        val result = useCase()

        assertEquals(LoadResult.Error(FailureReason.NOT_FOUND), result)
    }

    @Test
    fun `returns not found when B is missing`() = runTest {
        tripSelectionRepository.save(LocationSlot.A, location("Seoul A"))

        val result = useCase()

        assertEquals(LoadResult.Error(FailureReason.NOT_FOUND), result)
    }

    @Test
    fun `maps data exceptions to load errors`() = runTest {
        tripSelectionRepository.save(LocationSlot.A, location("Seoul A"))
        tripSelectionRepository.save(LocationSlot.B, location("Seoul B"))
        bookingRepository.error = DataException(FailureReason.NETWORK)

        val result = useCase()

        assertEquals(LoadResult.Error(FailureReason.NETWORK), result)
    }

    private fun location(address: String, nickname: String? = null) = SavedLocation(
        point = GeoPoint(1.3, 103.8),
        address = address,
        airQuality = AirQuality(value = 30),
        nickname = nickname
    )
}
