package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.testing.FakeAirQualityRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [GetAirQualityUseCase] using [FakeAirQualityRepository]. */
class GetAirQualityUseCaseTest {
    private val repository = FakeAirQualityRepository()
    private val useCase = GetAirQualityUseCase(repository)

    @Test
    fun `returns air quality from repository`() = runTest {
        repository.aqi = 80

        val result = useCase(1.3, 103.8)

        assertEquals(LoadResult.Success(AirQuality(80)), result)
    }

    @Test
    fun `maps data exceptions to load errors`() = runTest {
        repository.error = DataException(FailureReason.NETWORK)

        val result = useCase(1.3, 103.8)

        assertEquals(LoadResult.Error(FailureReason.NETWORK), result)
    }

    @Test
    fun `forceRefresh skips the coordinate cache`() = runTest {
        repository.aqi = 10

        val cached = useCase(1.0, 1.0)
        repository.aqi = 90
        val fromCache = useCase(1.0, 1.0)
        val refreshed = useCase(1.0, 1.0, forceRefresh = true)

        assertEquals(LoadResult.Success(AirQuality(10)), cached)
        assertEquals(LoadResult.Success(AirQuality(10)), fromCache)
        assertEquals(LoadResult.Success(AirQuality(90)), refreshed)
        assertEquals(listOf(false, false, true), repository.forceRefreshFlags)
        assertEquals(2, repository.fetchCount)
    }
}
