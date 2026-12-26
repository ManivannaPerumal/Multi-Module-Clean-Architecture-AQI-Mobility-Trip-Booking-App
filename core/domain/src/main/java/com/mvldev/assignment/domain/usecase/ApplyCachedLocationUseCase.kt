package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import javax.inject.Inject

/**
 * Assigns a cached location to A or B. Uses the cached address/nickname and
 * the current AQI (coordinate cache allowed).
 */
class ApplyCachedLocationUseCase @Inject constructor(
    private val locationCacheRepository: LocationCacheRepository,
    private val getAirQualityUseCase: GetAirQualityUseCase,
    private val tripSelectionRepository: TripSelectionRepository
) {
    suspend operator fun invoke(
        slot: LocationSlot,
        latitude: Double,
        longitude: Double
    ): LoadResult<SavedLocation> {
        val cached = locationCacheRepository.find(latitude, longitude)
            ?: return LoadResult.Error(FailureReason.NOT_FOUND)
        val airQuality = when (val result = getAirQualityUseCase(latitude, longitude)) {
            is LoadResult.Success -> result.data
            is LoadResult.Error -> AirQuality(value = null)
        }
        val saved = cached.copy(airQuality = airQuality)
        tripSelectionRepository.save(slot, saved)
        locationCacheRepository.upsert(saved)
        return LoadResult.Success(saved)
    }
}
