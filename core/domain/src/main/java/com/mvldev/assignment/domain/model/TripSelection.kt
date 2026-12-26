package com.mvldev.assignment.domain.model

/** In-memory A/B selection for the current session. */
data class TripSelection(
    val pointA: SavedLocation? = null,
    val pointB: SavedLocation? = null
)
