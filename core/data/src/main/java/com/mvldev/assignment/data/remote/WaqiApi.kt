package com.mvldev.assignment.data.remote

import com.mvldev.assignment.data.remote.dto.WaqiFeedDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * AQICN/WAQI geolocalized feed. Uses a dedicated Retrofit client with no mock interceptor.
 *
 * Request: `GET /feed/geo:{lat};{lng}/?token=`
 */
interface WaqiApi {
    /**
     * @param latLng `{lat};{lng}` already formatted; [encoded] keeps the semicolon
     * @param token WAQI API token
     */
    @GET("feed/geo:{latLng}/")
    suspend fun getGeoFeed(
        @Path(value = "latLng", encoded = true) latLng: String,
        @Query("token") token: String
    ): WaqiFeedDto
}
