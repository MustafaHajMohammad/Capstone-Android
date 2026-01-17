package com.mustafa.mycoffeeshopapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import com.mustafa.mycoffeeshopapp.data.repository.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MenuUiState(
    val menuItems: List<MenuItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedCategory: String? = null
)

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        loadMenu()
        refreshMenu()
    }

    private fun loadMenu() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            menuRepository.getAllMenuItems().collect { items ->
                _uiState.value = _uiState.value.copy(
                    menuItems = items,
                    isLoading = false
                )
            }
        }
    }

    fun refreshMenu() {
        viewModelScope.launch {
            try {
                menuRepository.refreshMenu()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to refresh menu"
                )
            }
        }
    }

    fun filterByCategory(category: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(selectedCategory = category)
            
            if (category == null) {
                menuRepository.getAllMenuItems().collect { items ->
                    _uiState.value = _uiState.value.copy(menuItems = items)
                }
            } else {
                menuRepository.getMenuItemsByCategory(category).collect { items ->
                    _uiState.value = _uiState.value.copy(menuItems = items)
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
