package com.mvldev.assignment.domain.model

/**
 * Location identity truncated to three decimal places.
 * `37.5642, 127.0016` and `37.5645, 127.0018` share the same key.
 */
data class CoordinateKey(
    val latitudeMilli: Long,
    val longitudeMilli: Long
) {
    /** Bundle-safe LazyColumn key. */
    val listKey: String
        get() = "$latitudeMilli,$longitudeMilli"

    companion object {
        fun from(latitude: Double, longitude: Double): CoordinateKey = CoordinateKey(
            latitudeMilli = (latitude * 1000).toLong(),
            longitudeMilli = (longitude * 1000).toLong()
        )
    }
}
