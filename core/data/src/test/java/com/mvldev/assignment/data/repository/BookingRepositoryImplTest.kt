package com.mvldev.assignment.data.repository

import com.mvldev.assignment.data.remote.BooksApi
import com.mvldev.assignment.data.remote.dto.BookLocationDto
import com.mvldev.assignment.data.remote.dto.BookRequestDto
import com.mvldev.assignment.data.remote.dto.BookResponseDto
import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.SavedLocation
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

/** Unit tests for [BookingRepositoryImpl] with a fake [BooksApi]. */
class BookingRepositoryImplTest {
    private val api = FakeBooksApi()
    private val repository = BookingRepositoryImpl(api, Dispatchers.Unconfined)

    @Test
    fun `create maps the response and stores latest`() = runTest {
        val created = repository.create(location("A"), location("B"))

        assertEquals("book-1", created.id)
        assertEquals(2500.0, created.price, 0.0)
        assertEquals("A", created.pointA.name)
        assertEquals(created, repository.latest.value)
        assertEquals(1, api.createCalls)
    }

    @Test
    fun `getBooks maps the monthly list`() = runTest {
        val books = repository.getBooks(year = 2026, month = 9)

        assertEquals(1, books.size)
        assertEquals("book-1", books.single().id)
        assertEquals(2026, api.lastYear)
        assertEquals(9, api.lastMonth)
    }

    @Test
    fun `network failures become data exceptions`() = runTest {
        api.error = IOException("offline")

        try {
            repository.create(location("A"), location("B"))
            fail("expected DataException")
        } catch (exception: DataException) {
            assertEquals(FailureReason.NETWORK, exception.reason)
        }
        assertNull(repository.latest.value)
    }
}

private class FakeBooksApi : BooksApi {
    var error: Throwable? = null
    var createCalls = 0
    var lastYear: Int? = null
    var lastMonth: Int? = null

    override suspend fun createBook(request: BookRequestDto): BookResponseDto {
        error?.let { throw it }
        createCalls++
        return BookResponseDto(
            a = request.a,
            b = request.b,
            price = 2500.0,
            id = "book-1"
        )
    }

    override suspend fun getBooks(year: Int, month: Int): List<BookResponseDto> {
        error?.let { throw it }
        lastYear = year
        lastMonth = month
        return listOf(
            BookResponseDto(
                a = BookLocationDto(1.0, 2.0, 10, "A"),
                b = BookLocationDto(3.0, 4.0, 20, "B"),
                price = 2500.0,
                id = "book-1"
            )
        )
    }
}

private fun location(address: String) = SavedLocation(
    point = GeoPoint(1.3, 103.8),
    address = address,
    airQuality = AirQuality(value = 40)
)
