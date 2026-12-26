package com.mvldev.assignment.ui.cache

import androidx.compose.runtime.Immutable
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation

/** UI state for Screen 5. [locations] must not be mutated after emission. */
@Immutable
data class CachedLocationsUiState(
    val slot: LocationSlot,
    val locations: List<SavedLocation>
)
