package com.mvldev.assignment.data.remote

import com.mvldev.assignment.data.remote.dto.BigDataCloudGeocodeDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * BigDataCloud reverse geocode to city.
 * Request: `GET /data/reverse-geocode?latitude=&longitude=&localityLanguage=&key=`
 *
 * Uses a dedicated Retrofit client with no mock interceptor.
 */
interface GeocodeApi {
    /**
     * @param latitude camera target latitude
     * @param longitude camera target longitude
     * @param localityLanguage ISO 639-1 language for names
     * @param key BigDataCloud API key
     */
    @GET("data/reverse-geocode")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("localityLanguage") localityLanguage: String,
        @Query("key") key: String
    ): BigDataCloudGeocodeDto
}
