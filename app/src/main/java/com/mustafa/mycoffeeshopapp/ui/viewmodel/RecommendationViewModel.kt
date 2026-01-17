package com.mustafa.mycoffeeshopapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import com.mustafa.mycoffeeshopapp.data.model.WeatherData
import com.mustafa.mycoffeeshopapp.data.repository.MenuRepository
import com.mustafa.mycoffeeshopapp.data.service.GeminiAIService
import com.mustafa.mycoffeeshopapp.data.service.RecommendationService
import com.mustafa.mycoffeeshopapp.data.service.WeatherService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecommendationUiState(
    val recommendations: List<MenuItem> = emptyList(),
    val weatherData: WeatherData? = null,
    val aiSuggestion: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class RecommendationViewModel @Inject constructor(
    private val menuRepository: MenuRepository,
    private val recommendationService: RecommendationService,
    private val geminiAIService: GeminiAIService,
    private val weatherService: WeatherService
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecommendationUiState())
    val uiState: StateFlow<RecommendationUiState> = _uiState.asStateFlow()

    private var menuItems: List<MenuItem> = emptyList()

    init {
        loadMenuItems()
        loadRecommendations()
        loadWeatherData()
    }

    private fun loadMenuItems() {
        viewModelScope.launch {
            menuRepository.getAllMenuItems().collect { items ->
                menuItems = items
                if (items.isNotEmpty()) {
                    loadRecommendations()
                }
            }
        }
    }

    fun loadRecommendations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val recommendations = recommendationService.getContextualRecommendations(
                menuItems = menuItems,
                weatherData = _uiState.value.weatherData
            )
            
            _uiState.value = _uiState.value.copy(
                recommendations = recommendations,
                isLoading = false
            )
        }
    }

    fun loadWeatherData() {
        viewModelScope.launch {
            try {
                // Default location (you can get actual location from user)
                val latitude = 40.7128 // Default to NYC (should be replaced with actual location)
                val longitude = -74.0060
                
                // Note: API key should be provided from BuildConfig
                // For now, use placeholder - Weather API is optional
                val apiKey = "YOUR_WEATHER_API_KEY"
                
                if (apiKey.isNotEmpty() && apiKey != "YOUR_WEATHER_API_KEY") {
                    val weatherResult = weatherService.getWeatherData(latitude, longitude, apiKey)
                if (weatherResult.isSuccess) {
                    weatherResult.getOrNull()?.let { weather ->
                        _uiState.value = _uiState.value.copy(weatherData = weather)
                        loadRecommendations() // Reload recommendations with weather data
                    }
                } else {
                    // Use default weather data if API fails
                    _uiState.value = _uiState.value.copy(
                        weatherData = WeatherData(temperature = 20.0, condition = "unknown", humidity = 50.0)
                    )
                }
                } else {
                    // Use default if API key not configured
                    _uiState.value = _uiState.value.copy(
                        weatherData = WeatherData(temperature = 20.0, condition = "unknown", humidity = 50.0)
                    )
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun getAISuggestion(userContext: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val result = geminiAIService.suggestDrink(
                userContext = userContext,
                menuItems = menuItems,
                weatherData = _uiState.value.weatherData
            )
            if (result.isSuccess) {
                result.getOrNull()?.let { suggestion ->
                    _uiState.value = _uiState.value.copy(
                        aiSuggestion = suggestion,
                        isLoading = false
                    )
                }
            } else {
                val e = result.exceptionOrNull() ?: Exception("Failed to get AI suggestion")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to get AI suggestion"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSuggestion() {
        _uiState.value = _uiState.value.copy(aiSuggestion = null)
    }
}
