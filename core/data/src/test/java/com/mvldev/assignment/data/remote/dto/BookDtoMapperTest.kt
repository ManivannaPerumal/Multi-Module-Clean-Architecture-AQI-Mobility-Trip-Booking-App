package com.mvldev.assignment.data.remote.dto

import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for book DTO mapping. */
class BookDtoMapperTest {
    @Test
    fun `saved location maps to a book location dto`() {
        val saved = SavedLocation(
            point = GeoPoint(1.3, 103.8),
            address = "Orchard Road",
            airQuality = AirQuality(value = 42),
            nickname = "Home"
        )

        assertEquals(
            BookLocationDto(
                latitude = 1.3,
                longitude = 103.8,
                aqi = 42,
                name = "Orchard Road",
                nickname = "Home"
            ),
            saved.toBookLocationDto()
        )
    }

    @Test
    fun `book location dto maps to a booked location`() {
        val dto = BookLocationDto(1.3, 103.8, 42, "Orchard Road", "Home")

        assertEquals(
            BookedLocation(1.3, 103.8, 42, "Orchard Road", "Home"),
            dto.toDomain()
        )
    }

    @Test
    fun `book response dto maps to a booking`() {
        val dto = BookResponseDto(
            a = BookLocationDto(1.0, 2.0, 10, "A", null),
            b = BookLocationDto(3.0, 4.0, 20, "B", "Nick"),
            price = 1500.0,
            id = "id-1"
        )

        assertEquals(
            Booking(
                pointA = BookedLocation(1.0, 2.0, 10, "A", null),
                pointB = BookedLocation(3.0, 4.0, 20, "B", "Nick"),
                price = 1500.0,
                id = "id-1"
            ),
            dto.toDomain()
        )
    }
}
