package com.mvldev.assignment.data.mock

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [BookingPriceCalculator]: Haversine km and 20 Rs/km with a 100 Rs floor. */
class BookingPriceCalculatorTest {
    @Test
    fun `same point is zero kilometres`() {
        assertEquals(0.0, BookingPriceCalculator.haversineKm(1.3, 103.8, 1.3, 103.8), DELTA)
    }

    @Test
    fun `ten kilometres due north is about ten km`() {
        val latB = 10.0 / (BookingPriceCalculator.EARTH_RADIUS_KM * Math.PI / 180.0)
        assertEquals(10.0, BookingPriceCalculator.haversineKm(0.0, 0.0, latB, 0.0), DELTA)
    }

    @Test
    fun `same point prices at the 100 Rs minimum`() {
        assertEquals(
            100.0,
            BookingPriceCalculator.priceRupees(1.3, 103.8, 1.3, 103.8),
            DELTA
        )
    }

    @Test
    fun `one kilometre is still the 100 Rs minimum`() {
        assertEquals(100.0, BookingPriceCalculator.priceRupees(1.0), DELTA)
    }

    @Test
    fun `ten kilometres costs 200 Rs`() {
        val latB = 10.0 / (BookingPriceCalculator.EARTH_RADIUS_KM * Math.PI / 180.0)
        assertEquals(200.0, BookingPriceCalculator.priceRupees(0.0, 0.0, latB, 0.0), DELTA)
        assertEquals(200.0, BookingPriceCalculator.priceRupees(10.0), DELTA)
    }

    @Test
    fun `price is rounded to two decimal places`() {
        // 5.123456 km * 20 = 102.46912 → 102.47
        assertEquals(102.47, BookingPriceCalculator.priceRupees(5.123456), DELTA)
    }

    private companion object {
        const val DELTA = 0.001
    }
}
