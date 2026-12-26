package com.mvldev.assignment.data.repository

import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for in-memory [LocationCacheRepositoryImpl]. */
class LocationCacheRepositoryImplTest {
    private val repository = LocationCacheRepositoryImpl()

    @Test
    fun `upsert replaces the same coordinate key and keeps newest first`() {
        repository.upsert(location(37.5642, 127.0016, "First"))
        repository.upsert(location(1.3, 103.8, "Other"))
        repository.upsert(location(37.5645, 127.0018, "Updated"))

        val locations = repository.locations.value
        assertEquals(2, locations.size)
        assertEquals("Updated", locations[0].address)
        assertEquals("Other", locations[1].address)
        assertEquals("Updated", repository.find(37.5642, 127.0016)?.address)
    }

    @Test
    fun `nickname update is reflected on the cached entry`() {
        repository.upsert(location(1.3, 103.8, "Orchard Road"))
        repository.upsert(
            location(1.3, 103.8, "Orchard Road").copy(nickname = "Home")
        )

        assertEquals("Home", repository.find(1.3, 103.8)?.nickname)
        assertEquals("Home", repository.locations.value.single().displayLabel)
    }

    private fun location(latitude: Double, longitude: Double, address: String) = SavedLocation(
        point = GeoPoint(latitude, longitude),
        address = address,
        airQuality = AirQuality(value = null)
    )
}
