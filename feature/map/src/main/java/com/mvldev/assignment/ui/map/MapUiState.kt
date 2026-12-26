package com.mvldev.assignment.ui.map

import androidx.compose.runtime.Immutable
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.SavedLocation

/** Primary action on the yellow V button. */
enum class MapAction {
    SET_A,
    SET_B,
    BOOK
}

/**
 * Screen 1 UI state. Labels come from [pointA]/[pointB]; [liveAqi] is the camera AQI.
 * [camera] is the last map position so Screen 2/5 can restore it.
 */
@Immutable
data class MapUiState(
    val pointA: SavedLocation? = null,
    val pointB: SavedLocation? = null,
    val liveAqi: AirQuality? = null,
    val action: MapAction = MapAction.SET_A,
    val isSaving: Boolean = false,
    val camera: MapCamera? = null
)

/** Last map camera target and zoom. */
@Immutable
data class MapCamera(
    val latitude: Double,
    val longitude: Double,
    val zoom: Float
)
