package com.mvldev.assignment.domain.repository

/** Reverse-geocodes a coordinate to a display address. */
interface GeocodeRepository {
    suspend fun lookupAddress(latitude: Double, longitude: Double): String
}
