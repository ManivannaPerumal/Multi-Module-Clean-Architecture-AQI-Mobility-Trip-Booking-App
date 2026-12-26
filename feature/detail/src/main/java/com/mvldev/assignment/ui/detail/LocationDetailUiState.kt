package com.mvldev.assignment.ui.detail

import androidx.compose.runtime.Immutable
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation

/** UI state for Screen 2. [nickname] is the draft value in the text field. */
@Immutable
data class LocationDetailUiState(
    val slot: LocationSlot,
    val location: SavedLocation?,
    val nickname: String = ""
)
