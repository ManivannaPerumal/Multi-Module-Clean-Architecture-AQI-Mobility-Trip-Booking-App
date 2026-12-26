package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import javax.inject.Inject

/**
 * Reverse-geocodes the marker, stores it as A or B, and upserts the location cache.
 * Does not wait on WAQI; [airQuality] is the already-loaded live value, if any.
 */
class SaveMapPointUseCase @Inject constructor(
    private val lookupLocationUseCase: LookupLocationUseCase,
    private val tripSelectionRepository: TripSelectionRepository,
    private val locationCacheRepository: LocationCacheRepository
) {
    suspend operator fun invoke(
        slot: LocationSlot,
        latitude: Double,
        longitude: Double,
        airQuality: AirQuality = AirQuality(value = null)
    ): LoadResult<SavedLocation> {
        val address = when (val addressResult = lookupLocationUseCase(latitude, longitude)) {
            is LoadResult.Success -> addressResult.data
            is LoadResult.Error -> return LoadResult.Error(addressResult.reason)
        }
        if (address.isBlank()) {
            return LoadResult.Error(FailureReason.NOT_FOUND)
        }
        val cached = locationCacheRepository.find(latitude, longitude)
        val saved = SavedLocation(
            point = GeoPoint(latitude, longitude),
            address = address,
            airQuality = airQuality,
            nickname = cached?.nickname
        )
        tripSelectionRepository.save(slot, saved)
        locationCacheRepository.upsert(saved)
        return LoadResult.Success(saved)
    }
}
