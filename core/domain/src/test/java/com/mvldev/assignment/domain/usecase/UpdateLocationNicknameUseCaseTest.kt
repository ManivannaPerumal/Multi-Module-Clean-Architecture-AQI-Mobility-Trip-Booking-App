package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for [UpdateLocationNicknameUseCase]. */
class UpdateLocationNicknameUseCaseTest {
    private val tripSelectionRepository = FakeTripSelectionRepository()
    private val locationCacheRepository = FakeLocationCacheRepository()
    private val useCase = UpdateLocationNicknameUseCase(
        tripSelectionRepository,
        locationCacheRepository
    )

    @Test
    fun `sets nickname and uses it as display label`() {
        tripSelectionRepository.save(LocationSlot.A, orchard())

        useCase(LocationSlot.A, "Home")

        val saved = tripSelectionRepository.get(LocationSlot.A)
        assertEquals("Home", saved?.nickname)
        assertEquals("Home", saved?.displayLabel)
        assertEquals("Orchard Road", saved?.address)
        assertEquals("Home", locationCacheRepository.find(1.3, 103.8)?.nickname)
    }

    @Test
    fun `blank nickname clears and falls back to address`() {
        tripSelectionRepository.save(
            LocationSlot.A,
            orchard().copy(nickname = "Home")
        )

        useCase(LocationSlot.A, "   ")

        val saved = tripSelectionRepository.get(LocationSlot.A)
        assertNull(saved?.nickname)
        assertEquals("Orchard Road", saved?.displayLabel)
    }

    @Test
    fun `clamps nickname to 20 characters`() {
        tripSelectionRepository.save(LocationSlot.B, orchard())
        val tooLong = "a".repeat(UpdateLocationNicknameUseCase.MAX_LENGTH + 5)

        useCase(LocationSlot.B, tooLong)

        val saved = tripSelectionRepository.get(LocationSlot.B)
        assertEquals(UpdateLocationNicknameUseCase.MAX_LENGTH, saved?.nickname?.length)
        assertEquals("a".repeat(UpdateLocationNicknameUseCase.MAX_LENGTH), saved?.nickname)
    }

    @Test
    fun `missing slot is a no-op`() {
        useCase(LocationSlot.A, "Home")

        assertNull(tripSelectionRepository.get(LocationSlot.A))
    }

    private fun orchard() = SavedLocation(
        point = GeoPoint(1.3, 103.8),
        address = "Orchard Road",
        airQuality = AirQuality(value = 42)
    )
}
