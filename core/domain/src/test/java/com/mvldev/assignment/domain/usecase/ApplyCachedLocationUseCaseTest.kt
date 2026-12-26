package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.testing.FakeAirQualityRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [ApplyCachedLocationUseCase]. */
class ApplyCachedLocationUseCaseTest {
    private val locationCacheRepository = FakeLocationCacheRepository()
    private val airQualityRepository = FakeAirQualityRepository()
    private val tripSelectionRepository = FakeTripSelectionRepository()
    private val useCase = ApplyCachedLocationUseCase(
        locationCacheRepository = locationCacheRepository,
        getAirQualityUseCase = GetAirQualityUseCase(airQualityRepository),
        tripSelectionRepository = tripSelectionRepository
    )

    @Test
    fun `fills the requested slot from the cache`() = runTest {
        locationCacheRepository.upsert(orchard())
        airQualityRepository.aqi = 61

        val result = useCase(LocationSlot.B, 1.3, 103.8)

        assertTrue(result is LoadResult.Success)
        val saved = (result as LoadResult.Success).data
        assertEquals("Orchard Road", saved.address)
        assertEquals("Home", saved.nickname)
        assertEquals(61, saved.airQuality.value)
        assertEquals(saved, tripSelectionRepository.get(LocationSlot.B))
        assertEquals(null, tripSelectionRepository.get(LocationSlot.A))
        assertEquals(false, airQualityRepository.forceRefreshFlags.single())
    }

    @Test
    fun `returns not found when the cache has no match`() = runTest {
        val result = useCase(LocationSlot.A, 1.3, 103.8)

        assertEquals(LoadResult.Error(FailureReason.NOT_FOUND), result)
        assertEquals(null, tripSelectionRepository.get(LocationSlot.A))
    }

    private fun orchard() = SavedLocation(
        point = GeoPoint(1.3, 103.8),
        address = "Orchard Road",
        airQuality = AirQuality(value = 10),
        nickname = "Home"
    )
}
