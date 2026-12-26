package com.mvldev.assignment.data.remote

import com.mvldev.assignment.data.remote.dto.BookRequestDto
import com.mvldev.assignment.data.remote.dto.BookResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit contract for bookings. Debug mocks generate `POST /books` from the
 * request body and `GET /books` from `year`/`month`.
 */
interface BooksApi {
    /** `POST /books` */
    @POST("books")
    suspend fun createBook(@Body request: BookRequestDto): BookResponseDto

    /** `GET /books?year=&month=` — usage history for a calendar month. */
    @GET("books")
    suspend fun getBooks(
        @Query("year") year: Int,
        @Query("month") month: Int
    ): List<BookResponseDto>
}
