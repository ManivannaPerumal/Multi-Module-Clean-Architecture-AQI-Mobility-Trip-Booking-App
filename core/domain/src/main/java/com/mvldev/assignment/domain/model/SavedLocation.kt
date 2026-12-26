package com.mvldev.assignment.domain.model

/**
 * Confirmed map point with reverse-geocoded address and AQI at save time.
 * [nickname] is optional; blank values are treated as unset.
 */
data class SavedLocation(
    val point: GeoPoint,
    val address: String,
    val airQuality: AirQuality,
    val nickname: String? = null
) {
    /** Nickname when set; otherwise the reverse-geocoded [address]. */
    val displayLabel: String
        get() = nickname?.takeIf { it.isNotBlank() } ?: address
}
