package com.mvldev.assignment.testing

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.repository.AirQualityRepository
import kotlinx.coroutines.delay

/**
 * In-memory [AirQualityRepository] for unit tests. Optional [delayMs] exercises
 * debounce / [kotlinx.coroutines.flow.flatMapLatest] cancellation.
 */
class FakeAirQualityRepository : AirQualityRepository {
    var aqi: Int? = 50
    var delayMs: Long = 0
    var error: DataException? = null
    val requestedPoints = mutableListOf<Pair<Double, Double>>()
    val forceRefreshFlags = mutableListOf<Boolean>()
    private val cache = mutableMapOf<String, AirQuality>()
    var fetchCount: Int = 0

    override suspend fun getAirQuality(
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean
    ): AirQuality {
        requestedPoints += latitude to longitude
        forceRefreshFlags += forceRefresh
        val key = "$latitude,$longitude"
        if (!forceRefresh) {
            cache[key]?.let { return it }
        }
        if (delayMs > 0) delay(delayMs)
        error?.let { throw it }
        fetchCount++
        val airQuality = AirQuality(value = aqiFor(latitude, longitude))
        cache[key] = airQuality
        return airQuality
    }

    private fun aqiFor(latitude: Double, longitude: Double): Int? =
        coordinateAqi["$latitude,$longitude"] ?: aqi

    var coordinateAqi: Map<String, Int?> = emptyMap()
}
