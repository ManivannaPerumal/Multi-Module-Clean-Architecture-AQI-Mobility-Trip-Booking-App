package com.mvldev.assignment.testing

import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.repository.DeviceLocationProvider

/** In-memory [DeviceLocationProvider] for unit tests. */
class FakeDeviceLocationProvider : DeviceLocationProvider {
    var location: GeoPoint? = null

    override suspend fun lastKnownLocation(): GeoPoint? = location
}
