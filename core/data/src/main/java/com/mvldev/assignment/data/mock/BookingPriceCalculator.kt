package com.mvldev.assignment.data.mock

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Straight-line booking price: 20 Rs per km with a 100 Rs minimum.
 * Pure math so unit tests do not need Android [android.location.Location].
 */
object BookingPriceCalculator {
    const val EARTH_RADIUS_KM = 6371.0
    const val RATE_RS_PER_KM = 20.0
    const val MINIMUM_PRICE_RS = 100.0

    /** Great-circle distance in kilometers (Haversine). */
    fun haversineKm(
        latitudeA: Double,
        longitudeA: Double,
        latitudeB: Double,
        longitudeB: Double
    ): Double {
        val dLat = Math.toRadians(latitudeB - latitudeA)
        val dLon = Math.toRadians(longitudeB - longitudeA)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitudeA)) * cos(Math.toRadians(latitudeB)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    /** @return rupees for [distanceKm], never below [MINIMUM_PRICE_RS], rounded to 2 decimals */
    fun priceRupees(distanceKm: Double): Double {
        val raw = maxOf(MINIMUM_PRICE_RS, distanceKm * RATE_RS_PER_KM)
        return round(raw * 100.0) / 100.0
    }

    fun priceRupees(
        latitudeA: Double,
        longitudeA: Double,
        latitudeB: Double,
        longitudeB: Double
    ): Double = priceRupees(
        haversineKm(latitudeA, longitudeA, latitudeB, longitudeB)
    )
}
