package com.mvldev.assignment.data.repository

import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for in-memory [TripSelectionRepositoryImpl]. */
class TripSelectionRepositoryImplTest {
    private val repository = TripSelectionRepositoryImpl()

    @Test
    fun `save stores A then B independently`() {
        val pointA = location("A")
        val pointB = location("B")

        repository.save(LocationSlot.A, pointA)
        repository.save(LocationSlot.B, pointB)

        assertEquals(pointA, repository.get(LocationSlot.A))
        assertEquals(pointB, repository.get(LocationSlot.B))
        assertEquals(pointA, repository.selection.value.pointA)
        assertEquals(pointB, repository.selection.value.pointB)
    }

    @Test
    fun `restore replaces both slots`() {
        repository.save(LocationSlot.A, location("old"))
        val pointA = location("A")
        val pointB = location("B")

        repository.restore(pointA, pointB)

        assertEquals(pointA, repository.get(LocationSlot.A))
        assertEquals(pointB, repository.get(LocationSlot.B))
    }

    @Test
    fun `clear empties both slots`() {
        repository.restore(location("A"), location("B"))

        repository.clear()

        assertNull(repository.get(LocationSlot.A))
        assertNull(repository.get(LocationSlot.B))
    }

    private fun location(address: String) = SavedLocation(
        point = GeoPoint(1.3, 103.8),
        address = address,
        airQuality = AirQuality(value = 40)
    )
}
