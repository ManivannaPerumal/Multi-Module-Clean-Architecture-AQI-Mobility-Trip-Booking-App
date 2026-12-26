package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for [GetSavedLocationUseCase] using [FakeTripSelectionRepository]. */
class GetSavedLocationUseCaseTest {
    private val repository = FakeTripSelectionRepository()
    private val useCase = GetSavedLocationUseCase(repository)

    @Test
    fun `returns null when the slot is empty`() {
        assertNull(useCase(LocationSlot.A))
        assertNull(useCase(LocationSlot.B))
    }

    @Test
    fun `returns the saved A and B points`() {
        val pointA = orchard()
        val pointB = orchard().copy(address = "Marina Bay")
        repository.save(LocationSlot.A, pointA)
        repository.save(LocationSlot.B, pointB)

        assertEquals(pointA, useCase(LocationSlot.A))
        assertEquals(pointB, useCase(LocationSlot.B))
        assertEquals(pointA, useCase.observe().value.pointA)
        assertEquals(pointB, useCase.observe().value.pointB)
    }
}

private fun orchard() = SavedLocation(
    point = GeoPoint(1.3, 103.8),
    address = "Orchard Road",
    airQuality = AirQuality(value = 42)
)
