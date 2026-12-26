package com.mvldev.assignment.domain.repository

import com.mvldev.assignment.domain.model.AirQuality

/** Loads AQI for a coordinate from WAQI. */
interface AirQualityRepository {
    /**
     * @param forceRefresh when true, skip the in-memory coordinate cache
     */
    suspend fun getAirQuality(
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): AirQuality
}
