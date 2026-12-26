package com.mvldev.assignment.ui.detail

import androidx.lifecycle.SavedStateHandle
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.usecase.GetSavedLocationUseCase
import com.mvldev.assignment.domain.usecase.UpdateLocationNicknameUseCase
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import com.mvldev.assignment.ui.navigation.AppRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for [LocationDetailViewModel] nickname draft and confirm. */
class LocationDetailViewModelTest {
    private val tripSelectionRepository = FakeTripSelectionRepository()

    @Test
    fun `prefills existing nickname`() {
        tripSelectionRepository.save(LocationSlot.A, orchard().copy(nickname = "Home"))

        val viewModel = createViewModel("a")

        assertEquals("Home", viewModel.uiState.value.nickname)
        assertEquals(LocationSlot.A, viewModel.uiState.value.slot)
    }

    @Test
    fun `confirm writes nickname to the session store`() {
        tripSelectionRepository.save(LocationSlot.A, orchard())
        val viewModel = createViewModel("a")

        viewModel.onNicknameChange("Office")
        viewModel.onConfirm()

        assertEquals("Office", tripSelectionRepository.get(LocationSlot.A)?.nickname)
        assertEquals("Office", tripSelectionRepository.get(LocationSlot.A)?.displayLabel)
    }

    @Test
    fun `confirm with blank nickname restores the address label`() {
        tripSelectionRepository.save(
            LocationSlot.B,
            orchard().copy(nickname = "Home")
        )
        val viewModel = createViewModel("b")

        viewModel.onNicknameChange("  ")
        viewModel.onConfirm()

        assertNull(tripSelectionRepository.get(LocationSlot.B)?.nickname)
        assertEquals("Orchard Road", tripSelectionRepository.get(LocationSlot.B)?.displayLabel)
    }

    @Test
    fun `draft nickname is capped at 20 characters`() {
        tripSelectionRepository.save(LocationSlot.A, orchard())
        val viewModel = createViewModel("a")

        viewModel.onNicknameChange("a".repeat(25))

        assertEquals(
            UpdateLocationNicknameUseCase.MAX_LENGTH,
            viewModel.uiState.value.nickname.length
        )
    }

    private fun createViewModel(slotArg: String): LocationDetailViewModel {
        return LocationDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(AppRoute.SLOT_ARG to slotArg)),
            getSavedLocationUseCase = GetSavedLocationUseCase(tripSelectionRepository),
            updateLocationNicknameUseCase = UpdateLocationNicknameUseCase(
                tripSelectionRepository,
                FakeLocationCacheRepository()
            )
        )
    }

    private fun orchard() = SavedLocation(
        point = GeoPoint(1.3, 103.8),
        address = "Orchard Road",
        airQuality = AirQuality(value = 42)
    )
}
