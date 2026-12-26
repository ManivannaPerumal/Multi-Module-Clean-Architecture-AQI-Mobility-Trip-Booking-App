package com.mvldev.assignment.ui.cache

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.usecase.ApplyCachedLocationUseCase
import com.mvldev.assignment.domain.usecase.GetAirQualityUseCase
import com.mvldev.assignment.testing.FakeAirQualityRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import com.mvldev.assignment.ui.navigation.AppRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Unit tests for [CachedLocationsViewModel] slot parsing and apply-on-select. */
@OptIn(ExperimentalCoroutinesApi::class)
class CachedLocationsViewModelTest {
    private val locationCacheRepository = FakeLocationCacheRepository()
    private val tripSelectionRepository = FakeTripSelectionRepository()
    private val airQualityRepository = FakeAirQualityRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `parses the slot argument and exposes cached locations`() {
        val cached = orchard()
        locationCacheRepository.upsert(cached)
        val viewModel = createViewModel("b")

        assertEquals(LocationSlot.B, viewModel.slot)
        assertEquals(listOf(cached), viewModel.locations.value)
    }

    @Test
    fun `selecting a cached location saves the slot and navigates back`() = runTest {
        val cached = orchard()
        locationCacheRepository.upsert(cached)
        airQualityRepository.aqi = 55
        val viewModel = createViewModel("a")

        viewModel.navigateBack.test {
            viewModel.onSelect(cached)
            awaitItem()
        }

        assertEquals(cached.point, tripSelectionRepository.get(LocationSlot.A)?.point)
        assertEquals(55, tripSelectionRepository.get(LocationSlot.A)?.airQuality?.value)
    }

    @Test
    fun `selecting a location that is not in the cache does not navigate`() = runTest {
        val viewModel = createViewModel("a")

        viewModel.navigateBack.test {
            viewModel.onSelect(orchard())
            expectNoEvents()
        }

        assertNull(tripSelectionRepository.get(LocationSlot.A))
    }

    private fun createViewModel(slotArg: String): CachedLocationsViewModel {
        return CachedLocationsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(AppRoute.SLOT_ARG to slotArg)),
            locationCacheRepository = locationCacheRepository,
            applyCachedLocationUseCase = ApplyCachedLocationUseCase(
                locationCacheRepository = locationCacheRepository,
                getAirQualityUseCase = GetAirQualityUseCase(airQualityRepository),
                tripSelectionRepository = tripSelectionRepository
            )
        )
    }

    private fun orchard() = SavedLocation(
        point = GeoPoint(1.3, 103.8),
        address = "Orchard Road",
        airQuality = AirQuality(value = 42)
    )
}
