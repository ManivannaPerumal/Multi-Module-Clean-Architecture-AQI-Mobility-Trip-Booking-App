package com.mvldev.assignment.domain.repository

import com.mvldev.assignment.domain.model.SavedLocation
import kotlinx.coroutines.flow.StateFlow

/**
 * Process-local catalog of previously searched locations, keyed by
 * [com.mvldev.assignment.domain.model.CoordinateKey].
 */
interface LocationCacheRepository {
    /** Newest-first unique locations. */
    val locations: StateFlow<List<SavedLocation>>

    /** Inserts or replaces the entry whose coordinates match to three decimals. */
    fun upsert(location: SavedLocation)

    fun find(latitude: Double, longitude: Double): SavedLocation?
}
