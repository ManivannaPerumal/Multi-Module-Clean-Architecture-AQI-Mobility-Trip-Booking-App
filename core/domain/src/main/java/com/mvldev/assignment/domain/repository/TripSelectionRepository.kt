package com.mvldev.assignment.domain.repository

import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.model.TripSelection
import kotlinx.coroutines.flow.StateFlow

/** Session store for A/B points. Not a ViewModel — screens read via their own VMs. */
interface TripSelectionRepository {
    val selection: StateFlow<TripSelection>
    fun save(slot: LocationSlot, location: SavedLocation)
    fun restore(pointA: SavedLocation, pointB: SavedLocation)
    fun get(slot: LocationSlot): SavedLocation?
    fun clear()
}
