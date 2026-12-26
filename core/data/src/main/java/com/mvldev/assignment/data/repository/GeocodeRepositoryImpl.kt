package com.mvldev.assignment.data.repository

import com.mvldev.assignment.data.BuildConfig
import com.mvldev.assignment.data.remote.GeocodeApi
import com.mvldev.assignment.data.remote.dto.toDisplayAddress
import com.mvldev.assignment.data.remote.toDataException
import com.mvldev.assignment.di.IoDispatcher
import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.model.CoordinateKey
import com.mvldev.assignment.domain.repository.GeocodeRepository
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Reverse-geocode via BigDataCloud. Never routed through the debug mock interceptor.
 */
@Singleton
class GeocodeRepositoryImpl @Inject constructor(
    private val geocodeApi: GeocodeApi,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : GeocodeRepository {
    private val cache = mutableMapOf<CoordinateKey, String>()

    override suspend fun lookupAddress(latitude: Double, longitude: Double): String =
        withContext(ioDispatcher) {
            val cacheKey = CoordinateKey.from(latitude, longitude)
            cache[cacheKey]?.let {
                Log.d(TAG, "Geocode cache hit for $latitude,$longitude -> $it")
                return@withContext it
            }

            runCatching {
                Log.d(TAG, "Geocode request lat=$latitude lng=$longitude")
                val dto = geocodeApi.reverseGeocode(
                    latitude = latitude,
                    longitude = longitude,
                    localityLanguage = LOCALITY_LANGUAGE,
                    key = BuildConfig.BDC_API_KEY
                )
                val address = dto.toDisplayAddress()
                Log.d(
                    TAG,
                    "Geocode plusCode=${dto.plusCode} city=${dto.city} locality=${dto.locality} address=$address"
                )
                address?.also { cache[cacheKey] = it }
                    ?: throw DataException(FailureReason.NOT_FOUND)
            }.getOrElse { error ->
                Log.e(TAG, "Geocode failed lat=$latitude lng=$longitude", error)
                throw error.toDataException()
            }
        }

    private companion object {
        const val TAG = "GeocodeRepository"
        const val LOCALITY_LANGUAGE = "en"
    }
}
