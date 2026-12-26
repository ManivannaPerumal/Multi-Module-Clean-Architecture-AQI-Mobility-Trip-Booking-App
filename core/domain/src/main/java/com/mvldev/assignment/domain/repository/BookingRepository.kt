package com.mvldev.assignment.domain.repository

import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.SavedLocation
import kotlinx.coroutines.flow.StateFlow

/**
 * Creates a booking via `POST /books`, holds the latest response for Screen 3,
 * and loads monthly usage history via `GET /books`.
 */
interface BookingRepository {
    val latest: StateFlow<Booking?>

    /**
     * @return the created booking, or throws [com.mvldev.assignment.domain.error.DataException]
     */
    suspend fun create(pointA: SavedLocation, pointB: SavedLocation): Booking

    /**
     * Usage history for [year] / [month] (month is 1–12).
     *
     * @return the full list for that month, or throws [com.mvldev.assignment.domain.error.DataException]
     */
    suspend fun getBooks(year: Int, month: Int): List<Booking>
}
