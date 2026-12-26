package com.mvldev.assignment.data.mock

import com.mvldev.assignment.data.remote.dto.BookLocationDto
import com.mvldev.assignment.data.remote.dto.BookRequestDto
import com.mvldev.assignment.data.remote.dto.BookResponseDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [BookMockResponses]: echo A/B and attach distance-based price. */
class BookMockResponsesTest {
    private val moshi = Moshi.Builder().build()
    private val requestAdapter = moshi.adapter(BookRequestDto::class.java)
    private val responseAdapter = moshi.adapter(BookResponseDto::class.java)

    @Test
    fun `echoes request locations nickname and computed price`() {
        val latB = 10.0 / (BookingPriceCalculator.EARTH_RADIUS_KM * Math.PI / 180.0)
        val requestJson = """
            {
              "a": {
                "latitude": 0.0,
                "longitude": 0.0,
                "aqi": 30,
                "name": "Seoul A Location",
                "nickname": "home"
              },
              "b": {
                "latitude": $latB,
                "longitude": 0.0,
                "aqi": 40,
                "name": "Seoul B Location",
                "nickname": "office"
              }
            }
        """.trimIndent()

        val json = BookMockResponses.echo(requestJson, moshi)
        val response = responseAdapter.fromJson(json)!!

        assertEquals(0.0, response.a.latitude, DELTA)
        assertEquals("Seoul A Location", response.a.name)
        assertEquals("home", response.a.nickname)
        assertEquals(30, response.a.aqi)
        assertEquals("office", response.b.nickname)
        assertEquals(200.0, response.price, DELTA)
        assertEquals(BookMockResponses.MOCK_BOOKING_ID, response.id)
    }

    @Test
    fun `short trip price is the 100 Rs minimum`() {
        val requestJson = """
            {
              "a": {"latitude": 1.3, "longitude": 103.8, "aqi": 10, "name": "A"},
              "b": {"latitude": 1.3, "longitude": 103.8, "aqi": 20, "name": "B"}
            }
        """.trimIndent()

        val json = BookMockResponses.echo(requestJson, moshi)
        val response = responseAdapter.fromJson(json)!!

        assertEquals(100.0, response.price, DELTA)
        assertTrue(json.contains("\"a\""))
        assertTrue(json.contains("\"b\""))
    }

    @Test
    fun `request adapter round-trips assignment example fields`() {
        val json = """
            {
              "a": {
                "latitude": 36.564,
                "longitude": 127.001,
                "aqi": 30,
                "name": "Seoul A Location"
              },
              "b": {
                "latitude": 36.567,
                "longitude": 127,
                "aqi": 40,
                "name": "Seoul B Location"
              }
            }
        """.trimIndent()
        val request = requestAdapter.fromJson(json)!!
        assertEquals(36.564, request.a.latitude, DELTA)
        assertEquals("Seoul B Location", request.b.name)
    }

    @Test
    fun `list without posted trips is empty`() {
        val json = BookMockResponses.list(moshi = moshi)
        assertEquals("[]", json)
    }

    @Test
    fun `list contains only posted trips`() {
        val posted = BookMockResponses.echoDto(
            BookRequestDto(
                a = BookLocationDto(0.0, 0.0, 1, "Posted A"),
                b = BookLocationDto(1.0, 1.0, 2, "Posted B")
            )
        )
        val json = BookMockResponses.list(listOf(posted), moshi)
        val type = Types.newParameterizedType(List::class.java, BookResponseDto::class.java)
        val books = moshi.adapter<List<BookResponseDto>>(type).fromJson(json)!!
        assertEquals(1, books.size)
        assertEquals("Posted A", books.single().a.name)
        assertEquals("Posted B", books.single().b.name)
    }

    private companion object {
        const val DELTA = 0.001
    }
}
