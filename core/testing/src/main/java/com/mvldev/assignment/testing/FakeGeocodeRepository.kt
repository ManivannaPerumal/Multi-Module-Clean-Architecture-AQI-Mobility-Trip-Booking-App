package com.mvldev.assignment.testing

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.repository.GeocodeRepository

/** In-memory [GeocodeRepository] for unit tests. */
class FakeGeocodeRepository : GeocodeRepository {
    var address: String = "Near 1.0, 1.0"
    var error: DataException? = null
    var unexpectedError: Exception? = null
    val requestedPoints = mutableListOf<Pair<Double, Double>>()

    override suspend fun lookupAddress(latitude: Double, longitude: Double): String {
        requestedPoints += latitude to longitude
        error?.let { throw it }
        unexpectedError?.let { throw it }
        return address.ifBlank { "Near $latitude, $longitude" }
    }
}
