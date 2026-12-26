package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.repository.AirQualityRepository
import javax.inject.Inject

/** Fetches live AQI for the map camera target. */
class GetAirQualityUseCase @Inject constructor(
    private val airQualityRepository: AirQualityRepository
) {
    suspend operator fun invoke(
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): LoadResult<AirQuality> = try {
        LoadResult.Success(
            airQualityRepository.getAirQuality(latitude, longitude, forceRefresh)
        )
    } catch (exception: DataException) {
        LoadResult.Error(exception.reason)
    } catch (_: Exception) {
        LoadResult.Error(FailureReason.UNKNOWN)
    }
}
