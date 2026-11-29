package com.example.weatherdemom3eui.data.model

import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val locationName: String,
    val latitude: Double = 40.41,
    val longitude: Double = -86.95,
    val cwa: String,
    val gridX: Int,
    val gridY: Int,
    val rainViewerHost: String = "https://tilecache.rainviewer.com",
    val rainViewerFrames: List<String> = emptyList(),
    val latestRadarPath: String? = null,
    val current: CurrentConditions,
    val activeAlertHeadline: String? = null,
    val activeAlertUrl: String? = null,
    val hourlyMeteogram: List<HourlyPoint> = emptyList()
)

@Serializable
data class CurrentConditions(
    val temperatureF: Double,
    val dewPointF: Double,
    val relativeHumidity: Int,
    val windSpeedMph: Double,
    val windDirection: String = "Calm",
    val precipChancePercent: Int = 0,
    val condition: String = "Partly Cloudy",
    val isDaytime: Boolean = true,
    val cloudBaseMeters: Double = 0.0
)

@Serializable
data class HourlyPoint(
    val hourLabel: String,
    val tempF: Double,
    val dewPointF: Double,
    val relativeHumidity: Int,
    val popPercent: Int,
    val windSpeedMph: Double,
    val windGustMph: Double? = null,
    val hasThunder: Boolean = false,
    val shortForecast: String = "",
    val isDaytime: Boolean = true
)
