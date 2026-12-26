package com.mvldev.assignment.domain.repository

import com.mvldev.assignment.domain.model.GeoPoint

/** Last/current device location. Permission must already be granted. */
interface DeviceLocationProvider {
    suspend fun lastKnownLocation(): GeoPoint?
}
