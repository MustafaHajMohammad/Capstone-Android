package com.mustafa.mycoffeeshopapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import com.mustafa.mycoffeeshopapp.data.repository.MenuRepository
import com.mustafa.mycoffeeshopapp.data.service.GeminiAIService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class AIChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage("Hello! I'm your AI barista. How can I help you today?", isUser = false)
    ),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val suggestedMenuItem: MenuItem? = null
)

@HiltViewModel
class AIChatViewModel @Inject constructor(
    private val geminiAIService: GeminiAIService,
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIChatUiState())
    val uiState: StateFlow<AIChatUiState> = _uiState.asStateFlow()

    private var menuItems: List<MenuItem> = emptyList()

    init {
        loadMenuItems()
    }

    private fun loadMenuItems() {
        viewModelScope.launch {
            menuRepository.getAllMenuItems().collect { items ->
                menuItems = items
            }
        }
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        viewModelScope.launch {
            // Add user message
            val userMsg = ChatMessage(userMessage, isUser = true)
            _uiState.value = _uiState.value.copy(
                messages = _uiState.value.messages + userMsg,
                isLoading = true,
                errorMessage = null
            )

            // Try to parse order from message
            val parsedItem = geminiAIService.parseOrderFromMessage(userMessage, menuItems).getOrNull()

            if (parsedItem != null) {
                // Item was identified, suggest it
                _uiState.value = _uiState.value.copy(
                    suggestedMenuItem = parsedItem,
                    isLoading = false
                )
                
                val botResponse = "I found ${parsedItem.name} on our menu! Would you like to add it to your cart?"
                val botMsg = ChatMessage(botResponse, isUser = false)
                _uiState.value = _uiState.value.copy(
                    messages = _uiState.value.messages + botMsg
                )
            } else {
                // Get conversational response
                val result = geminiAIService.generateConversationalResponse(
                    userMessage,
                    menuItems
                )
                if (result.isSuccess) {
                    result.getOrNull()?.let { response ->
                        val botMsg = ChatMessage(response, isUser = false)
                        _uiState.value = _uiState.value.copy(
                            messages = _uiState.value.messages + botMsg,
                            isLoading = false
                        )
                    }
                } else {
                    val e = result.exceptionOrNull() ?: Exception("Failed to generate response")
                    val errorMsg = ChatMessage(
                        "I apologize, but I'm having trouble processing your request right now. Please try again later.",
                        isUser = false
                    )
                    _uiState.value = _uiState.value.copy(
                        messages = _uiState.value.messages + errorMsg,
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSuggestion() {
        _uiState.value = _uiState.value.copy(suggestedMenuItem = null)
    }
}
