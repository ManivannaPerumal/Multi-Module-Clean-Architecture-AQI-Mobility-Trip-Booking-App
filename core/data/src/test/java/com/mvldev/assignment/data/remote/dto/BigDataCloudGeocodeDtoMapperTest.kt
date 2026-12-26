package com.mvldev.assignment.data.remote.dto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for [BigDataCloudGeocodeDto.toDisplayAddress]. */
class BigDataCloudGeocodeDtoMapperTest {
    @Test
    fun `puts plus code before locality city subdivision and country`() {
        val dto = BigDataCloudGeocodeDto(
            plusCode = "6JXWW35Q+X4",
            city = "Madurai",
            locality = "Madurai",
            principalSubdivision = "Tamil Nadu",
            countryName = "India"
        )

        assertEquals("6JXWW35Q+X4, Madurai, Tamil Nadu, India", dto.toDisplayAddress())
    }

    @Test
    fun `joins address without plus code when it is blank`() {
        val dto = BigDataCloudGeocodeDto(
            plusCode = " ",
            city = "Singapore",
            locality = "Orchard",
            principalSubdivision = "Central Region",
            countryName = "Singapore"
        )

        assertEquals("Orchard, Singapore, Central Region", dto.toDisplayAddress())
    }

    @Test
    fun `falls back to plus code when city fields are blank`() {
        val dto = BigDataCloudGeocodeDto(
            plusCode = "6JXWW35Q+X4",
            city = " ",
            locality = null,
            principalSubdivision = "",
            countryName = null
        )

        assertEquals("6JXWW35Q+X4", dto.toDisplayAddress())
    }

    @Test
    fun `returns null when every field is blank`() {
        val dto = BigDataCloudGeocodeDto(
            plusCode = "",
            city = "  ",
            locality = null,
            principalSubdivision = "",
            countryName = null
        )

        assertNull(dto.toDisplayAddress())
    }
}
