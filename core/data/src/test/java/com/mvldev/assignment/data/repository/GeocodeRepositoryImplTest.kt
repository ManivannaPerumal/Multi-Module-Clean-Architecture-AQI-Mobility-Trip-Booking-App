package com.mvldev.assignment.data.repository

import com.mvldev.assignment.data.remote.GeocodeApi
import com.mvldev.assignment.data.remote.dto.BigDataCloudGeocodeDto
import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

/** Unit tests for [GeocodeRepositoryImpl] with a fake [GeocodeApi]. */
class GeocodeRepositoryImplTest {
    private val api = FakeGeocodeApi()
    private val repository = GeocodeRepositoryImpl(api, Dispatchers.Unconfined)

    @Test
    fun `maps a reverse-geocode payload to a display address`() = runTest {
        api.dto = BigDataCloudGeocodeDto(
            plusCode = "6PH58QMX+2V",
            city = "Singapore",
            locality = "Orchard",
            principalSubdivision = "Central Region",
            countryName = "Singapore"
        )

        val address = repository.lookupAddress(1.3, 103.8)

        assertEquals("6PH58QMX+2V, Orchard, Singapore, Central Region", address)
        assertEquals(1, api.calls)
        assertEquals("en", api.lastLanguage)
    }

    @Test
    fun `cache hit skips the network`() = runTest {
        api.dto = BigDataCloudGeocodeDto(city = "Singapore")
        repository.lookupAddress(1.0, 1.0)
        api.dto = BigDataCloudGeocodeDto(city = "Changed")

        val cached = repository.lookupAddress(1.0, 1.0)

        assertEquals("Singapore", cached)
        assertEquals(1, api.calls)
    }

    @Test
    fun `blank payload is not found`() = runTest {
        api.dto = BigDataCloudGeocodeDto()

        try {
            repository.lookupAddress(1.0, 1.0)
            fail("expected DataException")
        } catch (exception: DataException) {
            assertEquals(FailureReason.NOT_FOUND, exception.reason)
        }
    }
}

private class FakeGeocodeApi : GeocodeApi {
    var dto: BigDataCloudGeocodeDto = BigDataCloudGeocodeDto(city = "Singapore")
    var calls = 0
    var lastLanguage: String? = null

    override suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
        localityLanguage: String,
        key: String
    ): BigDataCloudGeocodeDto {
        calls++
        lastLanguage = localityLanguage
        return dto
    }
}
