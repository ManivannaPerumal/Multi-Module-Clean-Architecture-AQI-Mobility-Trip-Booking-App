package com.mvldev.assignment.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * BigDataCloud reverse-geocode-to-city payload.
 */
@JsonClass(generateAdapter = true)
data class BigDataCloudGeocodeDto(
    val plusCode: String? = null,
    val city: String? = null,
    val locality: String? = null,
    val principalSubdivision: String? = null,
    val countryName: String? = null,
    val localityInfo: LocalityInfoDto? = null
)

@JsonClass(generateAdapter = true)
data class LocalityInfoDto(
    val administrative: List<AdministrativeDto>? = null
)

@JsonClass(generateAdapter = true)
data class AdministrativeDto(
    val order: Int,
    val name: String
)
