package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.model.TripSelection
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import javax.inject.Inject

/**
 * Restores A and B from a history record, refetching AQI because it may have changed.
 */
class RestoreBookingUseCase @Inject constructor(
    private val getAirQualityUseCase: GetAirQualityUseCase,
    private val locationCacheRepository: LocationCacheRepository,
    private val tripSelectionRepository: TripSelectionRepository
) {
    suspend operator fun invoke(booking: Booking): LoadResult<TripSelection> {
        val pointA = toSavedLocation(booking.pointA)
        val pointB = toSavedLocation(booking.pointB)
        locationCacheRepository.upsert(pointA)
        locationCacheRepository.upsert(pointB)
        tripSelectionRepository.restore(pointA, pointB)
        return LoadResult.Success(TripSelection(pointA = pointA, pointB = pointB))
    }

    private suspend fun toSavedLocation(location: BookedLocation): SavedLocation {
        val airQuality = when (
            val result = getAirQualityUseCase(
                latitude = location.latitude,
                longitude = location.longitude,
                forceRefresh = true
            )
        ) {
            is LoadResult.Success -> result.data
            is LoadResult.Error -> AirQuality(value = null)
        }
        return SavedLocation(
            point = GeoPoint(location.latitude, location.longitude),
            address = location.name,
            airQuality = airQuality,
            nickname = location.nickname
        )
    }
}
