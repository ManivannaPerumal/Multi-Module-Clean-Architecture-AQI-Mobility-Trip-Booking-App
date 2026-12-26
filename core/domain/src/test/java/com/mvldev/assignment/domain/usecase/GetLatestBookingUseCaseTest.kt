package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.testing.FakeBookingRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for [GetLatestBookingUseCase] using [FakeBookingRepository]. */
class GetLatestBookingUseCaseTest {
    private val repository = FakeBookingRepository()
    private val useCase = GetLatestBookingUseCase(repository)

    @Test
    fun `returns null when no booking has been stored`() {
        assertNull(useCase())
        assertNull(useCase.observe().value)
    }

    @Test
    fun `returns the latest stored booking`() {
        val booking = sampleBooking()
        repository.setLatest(booking)

        assertEquals(booking, useCase())
        assertEquals(booking, useCase.observe().value)
    }
}

private fun sampleBooking() = Booking(
    pointA = BookedLocation(36.564, 127.001, 30, "Seoul A Location", null),
    pointB = BookedLocation(36.567, 127.0, 40, "Seoul B Location", null),
    price = 10000.0
)
