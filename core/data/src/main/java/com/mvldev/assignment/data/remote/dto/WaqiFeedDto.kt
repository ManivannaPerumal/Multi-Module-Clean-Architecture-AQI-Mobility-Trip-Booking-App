package com.mvldev.assignment.data.remote.dto

import com.squareup.moshi.JsonClass

/** WAQI geolocalized feed envelope. */
@JsonClass(generateAdapter = true)
data class WaqiFeedDto(
    val status: String,
    val data: WaqiDataDto? = null
)

/** Station payload. [aqi] is null when WAQI reports "-". */
@JsonClass(generateAdapter = true)
data class WaqiDataDto(
    val aqi: AqiIndex? = null
)
