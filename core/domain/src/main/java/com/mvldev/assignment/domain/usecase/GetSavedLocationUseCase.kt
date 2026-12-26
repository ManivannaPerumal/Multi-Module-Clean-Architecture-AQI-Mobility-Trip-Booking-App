package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.model.TripSelection
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** Reads a confirmed A/B point from the session store. */
class GetSavedLocationUseCase @Inject constructor(
    private val tripSelectionRepository: TripSelectionRepository
) {
    operator fun invoke(slot: LocationSlot): SavedLocation? = tripSelectionRepository.get(slot)

    fun observe(): StateFlow<TripSelection> = tripSelectionRepository.selection
}
