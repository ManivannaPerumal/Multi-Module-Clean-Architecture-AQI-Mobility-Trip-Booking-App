package com.mvldev.assignment.data.repository

import com.mvldev.assignment.data.remote.WaqiApi
import com.mvldev.assignment.data.remote.dto.AqiIndex
import com.mvldev.assignment.data.remote.dto.WaqiDataDto
import com.mvldev.assignment.data.remote.dto.WaqiFeedDto
import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

/** Unit tests for [AirQualityRepositoryImpl] with a fake [WaqiApi]. */
class AirQualityRepositoryImplTest {
    private val api = FakeWaqiApi()
    private val repository = AirQualityRepositoryImpl(api, Dispatchers.Unconfined)

    @Test
    fun `maps an ok feed to air quality`() = runTest {
        api.feed = WaqiFeedDto(status = "ok", data = WaqiDataDto(aqi = AqiIndex(77)))

        val result = repository.getAirQuality(1.3, 103.8)

        assertEquals(77, result.value)
        assertEquals(1, api.calls)
        assertEquals("1.3;103.8", api.lastLatLng)
    }

    @Test
    fun `cache hit skips the network`() = runTest {
        api.feed = WaqiFeedDto(status = "ok", data = WaqiDataDto(aqi = AqiIndex(10)))
        repository.getAirQuality(1.0, 1.0)
        api.feed = WaqiFeedDto(status = "ok", data = WaqiDataDto(aqi = AqiIndex(90)))

        val cached = repository.getAirQuality(1.0, 1.0)

        assertEquals(10, cached.value)
        assertEquals(1, api.calls)
    }

    @Test
    fun `forceRefresh bypasses the cache`() = runTest {
        api.feed = WaqiFeedDto(status = "ok", data = WaqiDataDto(aqi = AqiIndex(10)))
        repository.getAirQuality(1.0, 1.0)
        api.feed = WaqiFeedDto(status = "ok", data = WaqiDataDto(aqi = AqiIndex(90)))

        val refreshed = repository.getAirQuality(1.0, 1.0, forceRefresh = true)

        assertEquals(90, refreshed.value)
        assertEquals(2, api.calls)
    }

    @Test
    fun `non-ok status is a network failure`() = runTest {
        api.feed = WaqiFeedDto(status = "error")

        try {
            repository.getAirQuality(1.0, 1.0)
            fail("expected DataException")
        } catch (exception: DataException) {
            assertEquals(FailureReason.NETWORK, exception.reason)
        }
    }
}

private class FakeWaqiApi : WaqiApi {
    var feed: WaqiFeedDto = WaqiFeedDto(status = "ok", data = WaqiDataDto(aqi = AqiIndex(1)))
    var calls = 0
    var lastLatLng: String? = null

    override suspend fun getGeoFeed(latLng: String, token: String): WaqiFeedDto {
        calls++
        lastLatLng = latLng
        return feed
    }
}
