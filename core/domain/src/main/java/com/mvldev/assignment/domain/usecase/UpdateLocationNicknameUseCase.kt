package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import javax.inject.Inject

/**
 * Sets or clears the optional nickname on a saved A/B point and the location cache.
 * Missing slots are ignored. Blank nicknames revert the Screen 1 label to the address.
 */
class UpdateLocationNicknameUseCase @Inject constructor(
    private val tripSelectionRepository: TripSelectionRepository,
    private val locationCacheRepository: LocationCacheRepository
) {
    operator fun invoke(slot: LocationSlot, nickname: String) {
        val current = tripSelectionRepository.get(slot) ?: return
        val normalized = nickname.trim()
            .take(MAX_LENGTH)
            .ifBlank { null }
        val updated = current.copy(nickname = normalized)
        tripSelectionRepository.save(slot, updated)
        locationCacheRepository.upsert(updated)
    }

    companion object {
        const val MAX_LENGTH = 20
    }
}
