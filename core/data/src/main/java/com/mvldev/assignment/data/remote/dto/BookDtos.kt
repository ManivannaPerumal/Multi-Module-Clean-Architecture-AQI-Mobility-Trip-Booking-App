package com.mvldev.assignment.data.remote.dto

import com.squareup.moshi.JsonClass

/** A or B location in `POST /books` request and response. */
@JsonClass(generateAdapter = true)
data class BookLocationDto(
    val latitude: Double,
    val longitude: Double,
    val aqi: Int? = null,
    val name: String,
    val nickname: String? = null
)

/** Body for `POST /books`. */
@JsonClass(generateAdapter = true)
data class BookRequestDto(
    val a: BookLocationDto,
    val b: BookLocationDto
)

/** Mocked `POST /books` response: echoed A/B plus computed [price]. */
@JsonClass(generateAdapter = true)
data class BookResponseDto(
    val a: BookLocationDto,
    val b: BookLocationDto,
    val price: Double,
    val id: String? = null
)
