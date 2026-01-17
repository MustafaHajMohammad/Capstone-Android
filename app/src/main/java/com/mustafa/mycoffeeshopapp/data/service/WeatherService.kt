package com.mustafa.mycoffeeshopapp.data.service

import com.mustafa.mycoffeeshopapp.data.model.WeatherData
import javax.inject.Inject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherApiResponse>
}

data class WeatherApiResponse(
    val main: MainWeather? = null,
    val weather: List<WeatherInfo> = emptyList(),
    val name: String? = null
)

data class MainWeather(
    val temp: Double? = null,
    val humidity: Double? = null
)

data class WeatherInfo(
    val main: String? = null,
    val description: String? = null
)

class WeatherService @Inject constructor(
    private val weatherApi: WeatherApiService
) {
    suspend fun getWeatherData(
        latitude: Double,
        longitude: Double,
        apiKey: String
    ): Result<WeatherData> {
        return try {
            val response = weatherApi.getCurrentWeather(
                latitude = latitude,
                longitude = longitude,
                apiKey = apiKey
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val weatherData = WeatherData(
                        temperature = body.main?.temp ?: 20.0,
                        condition = body.weather.firstOrNull()?.main?.lowercase() ?: "unknown",
                        humidity = body.main?.humidity ?: 50.0,
                        location = body.name.orEmpty()
                    )
                    Result.success(weatherData)
                } else {
                    Result.failure(Exception("Weather API returned empty body"))
                }
            } else {
                Result.failure(
                    Exception("Weather API failed: HTTP ${response.code()} ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
