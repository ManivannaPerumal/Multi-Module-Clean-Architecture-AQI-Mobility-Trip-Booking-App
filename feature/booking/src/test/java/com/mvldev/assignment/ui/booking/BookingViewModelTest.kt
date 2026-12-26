package com.mvldev.assignment.ui.booking

import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.usecase.GetLatestBookingUseCase
import com.mvldev.assignment.testing.FakeBookingRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import com.mvldev.assignment.ui.common.formatPrice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for [BookingViewModel] rendering the stored booking. */
class BookingViewModelTest {
    private val bookingRepository = FakeBookingRepository()
    private val tripSelectionRepository = FakeTripSelectionRepository()

    @Test
    fun `exposes stored booking and formatted whole-rupee price`() {
        val booking = sampleBooking(price = 200.0)
        bookingRepository.setLatest(booking)

        val viewModel = createViewModel()

        assertEquals(booking, viewModel.uiState.value.booking)
        assertEquals("200", viewModel.uiState.value.formattedPrice)
    }

    @Test
    fun `empty store yields a blank screen state`() {
        val viewModel = createViewModel()

        assertEquals(null, viewModel.uiState.value.booking)
        assertEquals("", viewModel.uiState.value.formattedPrice)
    }

    @Test
    fun `formatPrice limits to two digits after the decimal`() {
        assertEquals("100", formatPrice(100.0))
        assertEquals("200.5", formatPrice(200.5))
        assertEquals("200.57", formatPrice(200.567))
    }

    @Test
    fun `clearTripSelection empties A and B`() {
        tripSelectionRepository.save(LocationSlot.A, sampleLocation("A"))
        tripSelectionRepository.save(LocationSlot.B, sampleLocation("B"))
        val viewModel = createViewModel()

        viewModel.clearTripSelection()

        assertNull(tripSelectionRepository.get(LocationSlot.A))
        assertNull(tripSelectionRepository.get(LocationSlot.B))
    }

    private fun createViewModel() = BookingViewModel(
        GetLatestBookingUseCase(bookingRepository),
        tripSelectionRepository
    )

    private fun sampleBooking(price: Double) = Booking(
        pointA = BookedLocation(1.3, 103.8, 30, "Seoul A", "home"),
        pointB = BookedLocation(1.28, 103.85, 40, "Seoul B", "office"),
        price = price,
        id = "test-booking"
    )

    private fun sampleLocation(address: String) = SavedLocation(
        point = GeoPoint(1.3, 103.8),
        address = address,
        airQuality = AirQuality(value = 30)
    )
}
