package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.repository.GeocodeRepository
import javax.inject.Inject

/** Reverse-geocodes the marker position for A/B labels. */
class LookupLocationUseCase @Inject constructor(
    private val geocodeRepository: GeocodeRepository
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): LoadResult<String> = try {
        LoadResult.Success(geocodeRepository.lookupAddress(latitude, longitude))
    } catch (exception: DataException) {
        LoadResult.Error(exception.reason)
    } catch (_: Exception) {
        LoadResult.Error(FailureReason.UNKNOWN)
    }
}
