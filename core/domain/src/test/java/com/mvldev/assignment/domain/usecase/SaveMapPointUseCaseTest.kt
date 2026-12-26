package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.testing.FakeGeocodeRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [SaveMapPointUseCase] using fake repositories. */
class SaveMapPointUseCaseTest {
    private val geocodeRepository = FakeGeocodeRepository()
    private val tripSelectionRepository = FakeTripSelectionRepository()
    private val locationCacheRepository = FakeLocationCacheRepository()
    private val useCase = SaveMapPointUseCase(
        lookupLocationUseCase = LookupLocationUseCase(geocodeRepository),
        tripSelectionRepository = tripSelectionRepository,
        locationCacheRepository = locationCacheRepository
    )

    @Test
    fun `saves address without waiting on AQI`() = runTest {
        geocodeRepository.address = "Orchard Road"

        val result = useCase(LocationSlot.A, 1.3, 103.8)

        assertTrue(result is LoadResult.Success)
        val saved = (result as LoadResult.Success).data
        assertEquals("Orchard Road", saved.address)
        assertNull(saved.airQuality.value)
        assertEquals(saved, tripSelectionRepository.get(LocationSlot.A))
        assertEquals(saved, locationCacheRepository.find(1.3, 103.8))
    }

    @Test
    fun `stores provided live AQI with the address`() = runTest {
        geocodeRepository.address = "Orchard Road"

        val result = useCase(
            slot = LocationSlot.A,
            latitude = 1.3,
            longitude = 103.8,
            airQuality = AirQuality(value = 55)
        )

        val saved = (result as LoadResult.Success).data
        assertEquals(55, saved.airQuality.value)
    }

    @Test
    fun `returns error when geocode fails`() = runTest {
        geocodeRepository.error = DataException(FailureReason.NETWORK)

        val result = useCase(LocationSlot.A, 1.3, 103.8)

        assertEquals(LoadResult.Error(FailureReason.NETWORK), result)
        assertEquals(null, tripSelectionRepository.get(LocationSlot.A))
        assertEquals(null, locationCacheRepository.find(1.3, 103.8))
    }
}
