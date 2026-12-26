package com.mvldev.assignment.domain.model

/**
 * Air quality index from WAQI. [value] is null when the station reports "-".
 */
data class AirQuality(
    val value: Int?
)
