package com.mvldev.assignment.data.remote.dto

import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.SavedLocation

fun SavedLocation.toBookLocationDto(): BookLocationDto = BookLocationDto(
    latitude = point.latitude,
    longitude = point.longitude,
    aqi = airQuality.value,
    name = address,
    nickname = nickname
)

fun BookLocationDto.toDomain(): BookedLocation = BookedLocation(
    latitude = latitude,
    longitude = longitude,
    aqi = aqi,
    name = name,
    nickname = nickname
)

fun BookResponseDto.toDomain(): Booking = Booking(
    pointA = a.toDomain(),
    pointB = b.toDomain(),
    price = price,
    id = id
)
