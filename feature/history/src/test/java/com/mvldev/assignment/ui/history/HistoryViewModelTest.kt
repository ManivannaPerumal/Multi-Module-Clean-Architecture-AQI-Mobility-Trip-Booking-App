package com.mvldev.assignment.ui.history

import app.cash.turbine.test
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.usecase.GetAirQualityUseCase
import com.mvldev.assignment.domain.usecase.GetBooksUseCase
import com.mvldev.assignment.domain.usecase.RestoreBookingUseCase
import com.mvldev.assignment.testing.FakeAirQualityRepository
import com.mvldev.assignment.testing.FakeBookingRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import java.util.Calendar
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

/**
 * Unit tests for [HistoryViewModel]: client-side totals from the full
 * `GET /books` list, empty state, and retry after error.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    private val bookingRepository = FakeBookingRepository()
    private val airQualityRepository = FakeAirQualityRepository()
    private val locationCacheRepository = FakeLocationCacheRepository()
    private val tripSelectionRepository = FakeTripSelectionRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `exposes total count and summed price for the full list`() = runTest {
        bookingRepository.books = listOf(
            sampleBooking(nameA = "Seoul A Location", nameB = "Seoul B Location", price = 10000.0),
            sampleBooking(nameA = "Seoul C Location", nameB = "Seoul D Location", price = 20000.0)
        )
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val success = awaitItemMatching { it is HistoryUiState.Success } as HistoryUiState.Success
            assertEquals(2, success.totalCount)
            assertEquals("30000", success.formattedTotalPrice)
            assertEquals(2, success.books.size)
            val calendar = Calendar.getInstance()
            assertEquals(calendar.get(Calendar.YEAR), bookingRepository.lastYear)
            assertEquals(calendar.get(Calendar.MONTH) + 1, bookingRepository.lastMonth)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `empty list yields zero totals`() = runTest {
        bookingRepository.books = emptyList()
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val success = awaitItemMatching { it is HistoryUiState.Success } as HistoryUiState.Success
            assertEquals(0, success.totalCount)
            assertEquals("0", success.formattedTotalPrice)
            assertEquals(emptyList<Booking>(), success.books)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `error then retry reloads history`() = runTest {
        bookingRepository.error = DataException(FailureReason.NETWORK)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val error = awaitItemMatching { it is HistoryUiState.Error } as HistoryUiState.Error
            assertEquals(R.string.error_network, error.messageRes)

            bookingRepository.error = null
            bookingRepository.books = listOf(
                sampleBooking(nameA = "Seoul A Location", nameB = "Seoul B Location", price = 10000.0)
            )
            viewModel.retry()

            val success = awaitItemMatching { it is HistoryUiState.Success } as HistoryUiState.Success
            assertEquals(1, success.totalCount)
            assertEquals("10000", success.formattedTotalPrice)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `selecting a booking restores A and B and navigates`() = runTest {
        airQualityRepository.aqi = 77
        val booking = sampleBooking(
            nameA = "Seoul A Location",
            nameB = "Seoul B Location",
            price = 10000.0
        )
        val viewModel = createViewModel()

        viewModel.navigateToMap.test {
            viewModel.onBookingSelected(booking)
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals("Seoul A Location", tripSelectionRepository.get(LocationSlot.A)?.address)
        assertEquals("Seoul B Location", tripSelectionRepository.get(LocationSlot.B)?.address)
        assertEquals(77, tripSelectionRepository.get(LocationSlot.A)?.airQuality?.value)
        assertEquals(listOf(true, true), airQualityRepository.forceRefreshFlags)
    }

    @Test
    fun `clearTripSelection empties A and B`() = runTest {
        tripSelectionRepository.save(
            LocationSlot.A,
            SavedLocation(
                point = GeoPoint(1.3, 103.8),
                address = "A",
                airQuality = AirQuality(value = 30)
            )
        )
        tripSelectionRepository.save(
            LocationSlot.B,
            SavedLocation(
                point = GeoPoint(1.28, 103.85),
                address = "B",
                airQuality = AirQuality(value = 40)
            )
        )
        val viewModel = createViewModel()

        viewModel.clearTripSelection()

        assertNull(tripSelectionRepository.get(LocationSlot.A))
        assertNull(tripSelectionRepository.get(LocationSlot.B))
    }

    private fun createViewModel() = HistoryViewModel(
        getBooksUseCase = GetBooksUseCase(bookingRepository),
        restoreBookingUseCase = RestoreBookingUseCase(
            getAirQualityUseCase = GetAirQualityUseCase(airQualityRepository),
            locationCacheRepository = locationCacheRepository,
            tripSelectionRepository = tripSelectionRepository
        ),
        tripSelectionRepository = tripSelectionRepository
    )

    private suspend fun app.cash.turbine.ReceiveTurbine<HistoryUiState>.awaitItemMatching(
        predicate: (HistoryUiState) -> Boolean
    ): HistoryUiState {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }

    private fun sampleBooking(nameA: String, nameB: String, price: Double) = Booking(
        pointA = BookedLocation(36.564, 127.001, 30, nameA, null),
        pointB = BookedLocation(36.567, 127.0, 40, nameB, null),
        price = price
    )
}
