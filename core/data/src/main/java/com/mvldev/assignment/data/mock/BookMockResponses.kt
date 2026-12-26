package com.mvldev.assignment.data.mock

import com.mvldev.assignment.data.remote.dto.BookRequestDto
import com.mvldev.assignment.data.remote.dto.BookResponseDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

/**
 * Builds mocked `/books` JSON from the POST body or in-session posted trips.
 */
object BookMockResponses {
    const val MOCK_BOOKING_ID = "mock-booking"

    /**
     * @param requestJson `POST /books` body
     * @return JSON with the same `a`/`b` plus `price` and `id`
     */
    fun echo(
        requestJson: String,
        moshi: Moshi = Moshi.Builder().build(),
        id: String = MOCK_BOOKING_ID
    ): String {
        val request = moshi.adapter(BookRequestDto::class.java).fromJson(requestJson)
            ?: error("empty book request")
        val response = echoDto(request, id)
        return moshi.adapter(BookResponseDto::class.java).toJson(response)
    }

    fun echoDto(
        request: BookRequestDto,
        id: String = MOCK_BOOKING_ID
    ): BookResponseDto {
        val price = BookingPriceCalculator.priceRupees(
            latitudeA = request.a.latitude,
            longitudeA = request.a.longitude,
            latitudeB = request.b.latitude,
            longitudeB = request.b.longitude
        )
        return BookResponseDto(
            a = request.a,
            b = request.b,
            price = price,
            id = id
        )
    }

    /**
     * JSON array of in-session [posted] bookings. Empty when none have been posted.
     */
    fun list(
        posted: List<BookResponseDto> = emptyList(),
        moshi: Moshi = Moshi.Builder().build()
    ): String = listAdapter(moshi).toJson(posted)

    private fun listAdapter(moshi: Moshi) = moshi.adapter<List<BookResponseDto>>(
        Types.newParameterizedType(List::class.java, BookResponseDto::class.java)
    )
}
