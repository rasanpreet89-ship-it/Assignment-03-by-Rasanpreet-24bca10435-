package com.example.projectapplication2

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface SkyProvider {
    @GET("weather")
    suspend fun getInstant(
        @Query("q") city: String,
        @Query("units") system: String = "metric",
        @Query("appid") token: String
    ): Response<SkyInfo>

    @GET("forecast")
    suspend fun getExtended(
        @Query("q") city: String,
        @Query("units") system: String = "metric",
        @Query("appid") token: String
    ): Response<TimelineResponse>

    @GET("weather")
    suspend fun getInstantByCoord(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("units") system: String = "metric",
        @Query("appid") token: String
    ): Response<SkyInfo>

    @GET("forecast")
    suspend fun getExtendedByCoord(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("units") system: String = "metric",
        @Query("appid") token: String
    ): Response<TimelineResponse>
}
