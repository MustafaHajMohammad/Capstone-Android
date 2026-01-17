package com.mustafa.mycoffeeshopapp.data.model

data class WeatherData(
    val temperature: Double,
    val condition: String, // "sunny", "rainy", "cloudy", etc.
    val humidity: Double,
    val location: String = ""
)
