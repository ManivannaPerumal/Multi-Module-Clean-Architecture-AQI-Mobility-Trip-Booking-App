package com.mvldev.assignment.domain.model

/** A or B location returned by `POST /books`. */
data class BookedLocation(
    val latitude: Double,
    val longitude: Double,
    val aqi: Int?,
    val name: String,
    val nickname: String?
) {
    /** Nickname when set; otherwise the booked [name] (address). */
    val displayLabel: String
        get() = nickname?.takeIf { it.isNotBlank() } ?: name
}

/** Confirmed booking from `POST /books`. [price] is rupees. */
data class Booking(
    val pointA: BookedLocation,
    val pointB: BookedLocation,
    val price: Double,
    val id: String? = null
) {
    /** Stable LazyColumn key; falls back to A/B coordinates and price when [id] is absent. */
    val listKey: String
        get() = id ?: "${pointA.latitude},${pointA.longitude}|${pointB.latitude},${pointB.longitude}|$price"
}
