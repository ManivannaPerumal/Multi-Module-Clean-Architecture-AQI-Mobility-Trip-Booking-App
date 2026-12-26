package com.mvldev.assignment.testing

import com.mvldev.assignment.domain.model.CoordinateKey
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory [LocationCacheRepository] for unit tests. */
class FakeLocationCacheRepository : LocationCacheRepository {
    private val cache = LinkedHashMap<CoordinateKey, SavedLocation>()
    private val _locations = MutableStateFlow<List<SavedLocation>>(emptyList())
    override val locations: StateFlow<List<SavedLocation>> = _locations.asStateFlow()

    override fun upsert(location: SavedLocation) {
        val key = CoordinateKey.from(location.point.latitude, location.point.longitude)
        cache.remove(key)
        cache[key] = location
        _locations.value = cache.values.toList().asReversed()
    }

    override fun find(latitude: Double, longitude: Double): SavedLocation? =
        cache[CoordinateKey.from(latitude, longitude)]

    fun clear() {
        cache.clear()
        _locations.value = emptyList()
    }
}
