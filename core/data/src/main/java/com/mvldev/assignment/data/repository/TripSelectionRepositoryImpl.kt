package com.mvldev.assignment.data.repository

import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.model.TripSelection
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** In-memory A/B selection for the current process. */
@Singleton
class TripSelectionRepositoryImpl @Inject constructor() : TripSelectionRepository {
    private val _selection = MutableStateFlow(TripSelection())
    override val selection: StateFlow<TripSelection> = _selection.asStateFlow()

    override fun save(slot: LocationSlot, location: SavedLocation) {
        _selection.update { current ->
            when (slot) {
                LocationSlot.A -> current.copy(pointA = location)
                LocationSlot.B -> current.copy(pointB = location)
            }
        }
    }

    override fun restore(pointA: SavedLocation, pointB: SavedLocation) {
        _selection.value = TripSelection(pointA = pointA, pointB = pointB)
    }

    override fun get(slot: LocationSlot): SavedLocation? = when (slot) {
        LocationSlot.A -> _selection.value.pointA
        LocationSlot.B -> _selection.value.pointB
    }

    override fun clear() {
        _selection.value = TripSelection()
    }
}
