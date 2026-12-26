package com.mvldev.assignment.data.repository

import com.mvldev.assignment.data.BuildConfig
import com.mvldev.assignment.data.remote.WaqiApi
import com.mvldev.assignment.data.remote.toDataException
import com.mvldev.assignment.di.IoDispatcher
import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.CoordinateKey
import com.mvldev.assignment.domain.repository.AirQualityRepository
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Real WAQI geolocalized feed. Never routed through the debug mock interceptor.
 */
@Singleton
class AirQualityRepositoryImpl @Inject constructor(
    private val waqiApi: WaqiApi,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AirQualityRepository {
    private val cache = mutableMapOf<CoordinateKey, AirQuality>()

    override suspend fun getAirQuality(
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean
    ): AirQuality =
        withContext(ioDispatcher) {
            val cacheKey = CoordinateKey.from(latitude, longitude)
            if (!forceRefresh) {
                cache[cacheKey]?.let {
                    Log.d(TAG, "WAQI cache hit for $latitude,$longitude -> ${it.value}")
                    return@withContext it
                }
            }

            runCatching {
                Log.d(TAG, "WAQI request lat=$latitude lng=$longitude")
                val feed = waqiApi.getGeoFeed(
                    latLng = "$latitude;$longitude",
                    token = BuildConfig.WAQI_TOKEN
                )
                Log.d(TAG, "WAQI status=${feed.status} aqi=${feed.data?.aqi?.value}")
                if (feed.status != STATUS_OK) {
                    throw DataException(FailureReason.NETWORK)
                }
                val airQuality = AirQuality(value = feed.data?.aqi?.value)
                cache[cacheKey] = airQuality
                airQuality
            }.getOrElse { error ->
                Log.e(TAG, "WAQI failed lat=$latitude lng=$longitude", error)
                throw error.toDataException()
            }
        }

    private companion object {
        const val TAG = "WaqiRepository"
        const val STATUS_OK = "ok"
    }
}
