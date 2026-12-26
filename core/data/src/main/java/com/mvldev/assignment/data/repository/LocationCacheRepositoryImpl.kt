package com.mvldev.assignment.data.repository

import com.mvldev.assignment.domain.model.CoordinateKey
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory searched-location catalog. Newest unique coordinate wins. */
@Singleton
class LocationCacheRepositoryImpl @Inject constructor() : LocationCacheRepository {
    private val cache = LinkedHashMap<CoordinateKey, SavedLocation>()
    private val _locations = MutableStateFlow<List<SavedLocation>>(emptyList())
    override val locations: StateFlow<List<SavedLocation>> = _locations.asStateFlow()

    @Synchronized
    override fun upsert(location: SavedLocation) {
        val key = CoordinateKey.from(location.point.latitude, location.point.longitude)
        cache.remove(key)
        cache[key] = location
        _locations.value = cache.values.toList().asReversed()
    }

    @Synchronized
    override fun find(latitude: Double, longitude: Double): SavedLocation? =
        cache[CoordinateKey.from(latitude, longitude)]
}
