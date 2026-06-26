package com.example.projectapplication2

import com.google.gson.annotations.SerializedName

data class SkyInfo(
    val name: String,
    val main: ClimateData,
    val weather: List<SkyState>,
    val wind: AirFlow,
    val sys: Origin
)

data class ClimateData(
    val temp: Double,
    @SerializedName("feels_like") val apparent: Double,
    val humidity: Int,
    val pressure: Int
)

data class SkyState(
    val main: String,
    val description: String,
    val icon: String
)

data class AirFlow(
    val speed: Double
)

data class Origin(
    val country: String
)

data class TimelineResponse(
    val list: List<TimelineItem>
)

data class TimelineItem(
    val dt: Long,
    val main: ClimateData,
    val weather: List<SkyState>,
    @SerializedName("dt_txt") val dateStr: String
)
