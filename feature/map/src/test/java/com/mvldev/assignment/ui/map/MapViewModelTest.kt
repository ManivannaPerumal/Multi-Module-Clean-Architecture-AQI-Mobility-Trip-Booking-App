package com.mvldev.assignment.ui.map

import app.cash.turbine.test
import com.mvldev.assignment.domain.usecase.BookTripUseCase
import com.mvldev.assignment.domain.usecase.GetAirQualityUseCase
import com.mvldev.assignment.domain.usecase.LookupLocationUseCase
import com.mvldev.assignment.domain.usecase.SaveMapPointUseCase
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.testing.FakeAirQualityRepository
import com.mvldev.assignment.testing.FakeBookingRepository
import com.mvldev.assignment.testing.FakeDeviceLocationProvider
import com.mvldev.assignment.testing.FakeGeocodeRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [MapViewModel]: V-button Set A → Set B → Book, and AQI
 * debounce cancellation via fake repositories.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {
    private val airQualityRepository = FakeAirQualityRepository()
    private val geocodeRepository = FakeGeocodeRepository()
    private val tripSelectionRepository = FakeTripSelectionRepository()
    private val bookingRepository = FakeBookingRepository()
    private val deviceLocationProvider = FakeDeviceLocationProvider()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `V button advances Set A then Set B then Book`() = runTest {
        geocodeRepository.address = "Orchard Road"
        airQualityRepository.aqi = 42
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val initial = awaitItem()
            assertEquals(MapAction.SET_A, initial.action)
            assertNull(initial.pointA)

            viewModel.onConfirmPoint(1.3, 103.8)
            val afterA = awaitItemMatching { it.pointA != null || it.action == MapAction.SET_B }
            assertEquals(MapAction.SET_B, afterA.action)
            assertEquals("Orchard Road", afterA.pointA?.address)
            assertNull(afterA.pointB)

            geocodeRepository.address = "Marina Bay"
            viewModel.onConfirmPoint(1.28, 103.85)
            val afterB = awaitItemMatching { it.pointB != null || it.action == MapAction.BOOK }
            assertEquals(MapAction.BOOK, afterB.action)
            assertEquals("Marina Bay", afterB.pointB?.address)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Book posts trip then navigates without clearing selection`() = runTest {
        geocodeRepository.address = "Orchard Road"
        val viewModel = createViewModel()
        viewModel.onConfirmPoint(1.3, 103.8)
        geocodeRepository.address = "Marina Bay"
        viewModel.onConfirmPoint(1.28, 103.85)

        viewModel.navigateToBooking.test {
            viewModel.onBook()
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(MapAction.BOOK, viewModel.uiState.value.action)
        assertEquals("Orchard Road", viewModel.uiState.value.pointA?.address)
        assertEquals("Marina Bay", viewModel.uiState.value.pointB?.address)
        assertEquals("Orchard Road", bookingRepository.latest.value?.pointA?.name)
        assertEquals("Marina Bay", bookingRepository.latest.value?.pointB?.name)
    }

    @Test
    fun `latest camera AQI wins when panning quickly`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        airQualityRepository.delayMs = 500
        airQualityRepository.coordinateAqi = mapOf(
            "1.0,1.0" to 10,
            "2.0,2.0" to 90
        )
        val viewModel = createViewModel()

        viewModel.onCameraMoved(1.0, 1.0, 12f)
        advanceTimeBy(MapViewModel.CAMERA_AQI_DEBOUNCE_MS)
        runCurrent()
        viewModel.onCameraMoved(2.0, 2.0, 12f)
        advanceTimeBy(MapViewModel.CAMERA_AQI_DEBOUNCE_MS)
        runCurrent()
        advanceUntilIdle()

        assertEquals(90, viewModel.uiState.value.liveAqi?.value)
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
    }

    @Test
    fun `onCameraMoved stores last camera`() = runTest {
        val viewModel = createViewModel()

        viewModel.onCameraMoved(1.4, 103.9, 15f)

        val camera = viewModel.uiState.value.camera!!
        assertEquals(1.4, camera.latitude, 0.0)
        assertEquals(103.9, camera.longitude, 0.0)
        assertEquals(15f, camera.zoom, 0.01f)
    }

    @Test
    fun `resetToDefault clears selection camera and action`() = runTest {
        geocodeRepository.address = "Orchard Road"
        val viewModel = createViewModel()
        viewModel.onConfirmPoint(1.3, 103.8)
        geocodeRepository.address = "Marina Bay"
        viewModel.onConfirmPoint(1.28, 103.85)
        viewModel.onCameraMoved(1.4, 103.9, 15f)

        viewModel.resetToDefault()

        val state = viewModel.uiState.value
        assertEquals(MapAction.SET_A, state.action)
        assertNull(state.pointA)
        assertNull(state.pointB)
        assertNull(state.camera)
        assertNull(state.liveAqi)
        assertNull(tripSelectionRepository.get(LocationSlot.A))
        assertNull(tripSelectionRepository.get(LocationSlot.B))
    }

    @Test
    fun `location permission recenters after resetToDefault`() = runTest {
        deviceLocationProvider.location = GeoPoint(1.3, 103.8)
        val viewModel = createViewModel()

        viewModel.moveCamera.test {
            viewModel.onLocationPermissionGranted()
            awaitItem()
            viewModel.resetToDefault()
            val again = awaitItem()
            assertEquals(1.3, again.latitude, 0.0)
            assertEquals(103.8, again.longitude, 0.0)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `location permission centers the camera only once`() = runTest {
        deviceLocationProvider.location = GeoPoint(1.3, 103.8)
        val viewModel = createViewModel()

        viewModel.moveCamera.test {
            viewModel.onLocationPermissionGranted()
            val first = awaitItem()
            assertEquals(1.3, first.latitude, 0.0)
            assertEquals(103.8, first.longitude, 0.0)

            viewModel.onLocationPermissionGranted()
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `restoring or setting point B moves camera to point B`() = runTest {
        geocodeRepository.address = "Orchard Road"
        val viewModel = createViewModel()

        viewModel.moveCamera.test {
            // Confirm Point A
            viewModel.onConfirmPoint(1.3, 103.8)

            // Confirm Point B or restore booking
            geocodeRepository.address = "Marina Bay"
            viewModel.onConfirmPoint(1.28, 103.85)

            val moved = awaitItem()
            assertEquals(1.28, moved.latitude, 0.001)
            assertEquals(103.85, moved.longitude, 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createViewModel(): MapViewModel {
        val getAirQuality = GetAirQualityUseCase(airQualityRepository)
        val lookupLocation = LookupLocationUseCase(geocodeRepository)
        val saveMapPoint = SaveMapPointUseCase(
            lookupLocationUseCase = lookupLocation,
            tripSelectionRepository = tripSelectionRepository,
            locationCacheRepository = FakeLocationCacheRepository()
        )
        val bookTrip = BookTripUseCase(
            tripSelectionRepository = tripSelectionRepository,
            bookingRepository = bookingRepository
        )
        return MapViewModel(
            getAirQualityUseCase = getAirQuality,
            saveMapPointUseCase = saveMapPoint,
            bookTripUseCase = bookTrip,
            tripSelectionRepository = tripSelectionRepository,
            deviceLocationProvider = deviceLocationProvider
        )
    }

    private suspend fun app.cash.turbine.ReceiveTurbine<MapUiState>.awaitItemMatching(
        predicate: (MapUiState) -> Boolean
    ): MapUiState {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }
}
