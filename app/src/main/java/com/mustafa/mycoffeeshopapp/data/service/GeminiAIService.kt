package com.mustafa.mycoffeeshopapp.data.service

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.GenerateContentResponse
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiAIService @Inject constructor() {
    private var generativeModel: GenerativeModel? = null

    fun initialize(apiKey: String) {
        // Use "gemini-1.5-flash" or "gemini-pro"
        generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey
        )
    }

    suspend fun generateConversationalResponse(
        userMessage: String,
        menuItems: List<MenuItem>,
        context: Map<String, Any> = emptyMap()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val model = generativeModel ?: return@withContext Result.failure(
                Exception("Gemini AI not initialized. Please provide API key.")
            )

            val prompt = buildPrompt(userMessage, menuItems, context)
            val response: GenerateContentResponse = model.generateContent(prompt)

            // FIX: Use ?: error handling to convert String? to String
            val text = response.text ?: "I'm sorry, I couldn't process that request."
            Result.success(text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun suggestDrink(
        userContext: String,
        menuItems: List<MenuItem>,
        weatherData: com.mustafa.mycoffeeshopapp.data.model.WeatherData? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val model = generativeModel ?: return@withContext Result.failure(
                Exception("Gemini AI not initialized")
            )

            val timeOfDay = getTimeOfDay()
            val weatherContext = if (weatherData != null) {
                "Current weather: ${weatherData.temperature}°C, ${weatherData.condition}"
            } else {
                ""
            }

            val prompt = """
                You are an AI barista for a coffee shop. Based on the following context, suggest the best drink from the menu.
                
                User context: $userContext
                Time of day: $timeOfDay
                $weatherContext
                
                Available menu items:
                ${menuItems.joinToString("\n") { "- ${it.name}: ${it.description} ($${it.price}) - Tags: ${it.tags.joinToString(", ")}" }}
                
                Provide a single drink suggestion with a brief explanation (2-3 sentences max). 
                Format: "I recommend [Drink Name]. [Brief explanation]"
            """.trimIndent()

            val response: GenerateContentResponse = model.generateContent(prompt)

            // FIX: Ensure non-null string
            val text = response.text ?: "I recommend a classic Black Coffee. It's always a great choice!"
            Result.success(text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun parseOrderFromMessage(
        message: String,
        menuItems: List<MenuItem>
    ): Result<MenuItem?> = withContext(Dispatchers.IO) {
        try {
            val model = generativeModel ?: return@withContext Result.failure(
                Exception("Gemini AI not initialized")
            )

            val prompt = """
                You are an AI barista parsing a customer's order. Extract the drink name from the following message and match it to one of the menu items.
                
                Customer message: "$message"
                
                Menu items:
                ${menuItems.mapIndexed { index, item -> "${index + 1}. ${item.name} (${item.description})" }.joinToString("\n")}
                
                Respond with ONLY the exact menu item name that matches the customer's request, or "NOT_FOUND" if no match.
            """.trimIndent()

            val response: GenerateContentResponse = model.generateContent(prompt)

            // FIX: Safe call and trim
            val drinkName = response.text?.trim() ?: "NOT_FOUND"

            val menuItem = menuItems.find {
                it.name.equals(drinkName, ignoreCase = true) ||
                        drinkName.contains(it.name, ignoreCase = true)
            }

            Result.success(menuItem)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildPrompt(
        userMessage: String,
        menuItems: List<MenuItem>,
        context: Map<String, Any>
    ): String {
        val menuList = menuItems.joinToString("\n") {
            "- ${it.name}: ${it.description} ($${it.price})"
        }

        return """
            You are an AI barista for a coffee shop. You're friendly, helpful, and can help customers order drinks.
            
            Available menu:
            $menuList
            
            Current context: ${context.entries.joinToString(", ") { "${it.key}: ${it.value}" }}
            
            Customer: $userMessage
            
            Respond naturally as a barista would, helping the customer with their order or questions.
            If they want to order a drink, acknowledge it and confirm the details.
        """.trimIndent()
    }

    private fun getTimeOfDay(): String {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..20 -> "Evening"
            else -> "Night"
        }
    }
}