package com.mvldev.assignment.data.remote.dto

/**
 * Builds a display label using the two administrative entries with the highest order values.
 * Fallback to plus code and other fields if administrative info is missing.
 */
fun BigDataCloudGeocodeDto.toDisplayAddress(): String? {
    val administrative = localityInfo?.administrative
    if (!administrative.isNullOrEmpty()) {
        val topTwo = administrative.sortedBy { it.order }.takeLast(2)
        return topTwo.joinToString(", ") { it.name }
    }

    val parts = listOf(plusCode, locality, city, principalSubdivision, countryName)
        .map { it?.trim().orEmpty() }
        .filter { it.isNotEmpty() }
        .distinct()
    return parts.takeIf { it.isNotEmpty() }?.joinToString(", ")
}
