package com.mustafa.mycoffeeshopapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mustafa.mycoffeeshopapp.data.model.CartItem
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import com.mustafa.mycoffeeshopapp.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val totalPrice: Double = 0.0,
    val isLoading: Boolean = false
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadCart(userId: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            cartRepository.getCartItems(userId).collect { items ->
                val total = items.sumOf { it.totalPrice }
                _uiState.update { it.copy(cartItems = items, totalPrice = total, isLoading = false) }
            }
        }
    }

    fun addItemToCart(menuItem: MenuItem, size: String, modifiers: Map<String, String>, userId: String) {
        viewModelScope.launch {
            val newItem = CartItem(
                id = System.currentTimeMillis().toString(),
                menuItemId = menuItem.id,
                menuItemName = menuItem.name,
                price = menuItem.price,
                quantity = 1,
                size = size,
                selectedModifiers = modifiers,
                userId = userId
            )
            cartRepository.addItemToCart(newItem)
        }
    }

    fun removeItem(item: CartItem) {
        viewModelScope.launch {
            cartRepository.removeItemFromCart(item)
        }
    }

    fun updateQuantity(item: CartItem, newQuantity: Int) {
        viewModelScope.launch {
            if (newQuantity < 1) {
                removeItem(item)
            } else {
                val updated = item.copy(quantity = newQuantity)
                cartRepository.updateCartItem(updated)
            }
        }
    }

    fun clearCart(userId: String) {
        viewModelScope.launch {
            cartRepository.clearCart(userId)
            // State updates automatically via Flow
        }
    }
}
