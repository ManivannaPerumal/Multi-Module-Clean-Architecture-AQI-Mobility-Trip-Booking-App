package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.testing.FakeAirQualityRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [RestoreBookingUseCase]. */
class RestoreBookingUseCaseTest {
    private val airQualityRepository = FakeAirQualityRepository()
    private val locationCacheRepository = FakeLocationCacheRepository()
    private val tripSelectionRepository = FakeTripSelectionRepository()
    private val useCase = RestoreBookingUseCase(
        getAirQualityUseCase = GetAirQualityUseCase(airQualityRepository),
        locationCacheRepository = locationCacheRepository,
        tripSelectionRepository = tripSelectionRepository
    )

    @Test
    fun `sets both slots with fresh AQI and caches the locations`() = runTest {
        airQualityRepository.aqi = 88

        val result = useCase(sampleBooking())

        assertTrue(result is LoadResult.Success)
        val pointA = tripSelectionRepository.get(LocationSlot.A)
        val pointB = tripSelectionRepository.get(LocationSlot.B)
        assertEquals("Seoul A Location", pointA?.address)
        assertEquals("home", pointA?.nickname)
        assertEquals(88, pointA?.airQuality?.value)
        assertEquals("Seoul B Location", pointB?.address)
        assertEquals(88, pointB?.airQuality?.value)
        assertEquals(listOf(true, true), airQualityRepository.forceRefreshFlags)
        assertEquals("Seoul A Location", locationCacheRepository.find(36.564, 127.001)?.address)
        assertEquals("Seoul B Location", locationCacheRepository.find(36.567, 127.0)?.address)
    }

    private fun sampleBooking() = Booking(
        pointA = BookedLocation(36.564, 127.001, 30, "Seoul A Location", "home"),
        pointB = BookedLocation(36.567, 127.0, 40, "Seoul B Location", null),
        price = 10000.0
    )
}
