package com.mvldev.assignment.testing

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory [BookingRepository] for unit and instrumented tests. */
class FakeBookingRepository : BookingRepository {
    var error: DataException? = null
    var nextBooking: Booking? = null
    var books: List<Booking> = emptyList()
    var lastYear: Int? = null
    var lastMonth: Int? = null

    private val _latest = MutableStateFlow<Booking?>(null)
    override val latest: StateFlow<Booking?> = _latest.asStateFlow()

    override suspend fun create(pointA: SavedLocation, pointB: SavedLocation): Booking {
        error?.let { throw it }
        val booking = nextBooking ?: Booking(
            pointA = pointA.toBookedLocation(),
            pointB = pointB.toBookedLocation(),
            price = 100.0,
            id = "test-booking"
        )
        _latest.value = booking
        books = books + booking
        return booking
    }

    override suspend fun getBooks(year: Int, month: Int): List<Booking> {
        lastYear = year
        lastMonth = month
        error?.let { throw it }
        return books
    }

    fun setLatest(booking: Booking?) {
        _latest.value = booking
    }
}

private fun SavedLocation.toBookedLocation() = BookedLocation(
    latitude = point.latitude,
    longitude = point.longitude,
    aqi = airQuality.value,
    name = address,
    nickname = nickname
)
