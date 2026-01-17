package com.mustafa.mycoffeeshopapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mustafa.mycoffeeshopapp.data.model.CartItem
import com.mustafa.mycoffeeshopapp.data.model.Order
import com.mustafa.mycoffeeshopapp.data.model.OrderStatus
import com.mustafa.mycoffeeshopapp.data.repository.OrderRepository
import com.mustafa.mycoffeeshopapp.data.service.WaitTimeEstimator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

data class OrderUiState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val estimatedWaitTime: Int = 0,
    /**
     * True only right after a successful createOrder().
     * UI should call consumeOrderCreated() after handling.
     */
    val orderJustCreated: Boolean = false
)

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val waitTimeEstimator: WaitTimeEstimator
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    fun loadOrders(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            orderRepository.getOrdersByUser(userId).collect { orders ->
                updateWaitTime()
                _uiState.value = _uiState.value.copy(
                    orders = orders,
                    isLoading = false
                )
            }
        }
    }

    fun createOrder(
        userId: String,
        cartItems: List<CartItem>,
        totalPrice: Double
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, orderJustCreated = false)

            try {
                // Calculate estimated wait time
                val activeOrders = orderRepository.getActiveOrders().first()
                val waitTime = waitTimeEstimator.estimateWaitTime(activeOrders)

                val order = Order(
                    userId = userId,
                    items = cartItems,
                    totalPrice = totalPrice,
                    status = OrderStatus.PENDING.name,
                    estimatedWaitTime = waitTime
                )

                // Protect against infinite loading if Firestore/network hangs.
                // Use withTimeoutOrNull so we can show a friendly message instead of a raw exception.
                val result = withTimeoutOrNull(30_000) {
                    orderRepository.createOrder(order)
                }

                if (result == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Network timeout while confirming your order. Please try again."
                    )
                    return@launch
                }

                if (result.isSuccess) {
                    _uiState.value = _uiState.value.copy(isLoading = false, orderJustCreated = true)
                } else {
                    val e = result.exceptionOrNull() ?: Exception("Failed to create order")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to create order"
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Network timeout while confirming your order. Please try again."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Could not place your order. Please try again."
                )
            }
        }
    }

    fun consumeOrderCreated() {
        _uiState.value = _uiState.value.copy(orderJustCreated = false)
    }

    private fun updateWaitTime() {
        viewModelScope.launch {
            try {
                val activeOrders = orderRepository.getActiveOrders().first()
                val waitTime = waitTimeEstimator.estimateWaitTime(activeOrders)
                _uiState.value = _uiState.value.copy(estimatedWaitTime = waitTime)
            } catch (_: Exception) {
                // silent
            }
        }
    }

    fun refreshOrders(userId: String) {
        viewModelScope.launch {
            try {
                orderRepository.syncOrdersFromFirestore(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to refresh orders"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
