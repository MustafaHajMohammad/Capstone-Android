package com.mustafa.mycoffeeshopapp.data.repository

import com.mustafa.mycoffeeshopapp.data.local.dao.CartDao
import com.mustafa.mycoffeeshopapp.data.local.dao.MenuDao
import com.mustafa.mycoffeeshopapp.data.model.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first // CRITICAL FIX: Required for .first()
import java.util.UUID // For better unique IDs
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val cartDao: CartDao,
    private val menuDao: MenuDao
) {
    /**
     * Observes the list of cart items for a specific user.
     */
    fun getCartItems(userId: String): Flow<List<CartItem>> {
        return cartDao.getCartItems(userId)
    }

    /**
     * Logic to add an item or increment quantity if it already exists with same options.
     */
    suspend fun addItemToCart(cartItem: CartItem) {
        // .first() collects the latest list from the Flow once and then stops
        val existingItems = cartDao.getCartItems(cartItem.userId).first()

        val existingItem = existingItems.find { item ->
            item.menuItemId == cartItem.menuItemId &&
                    item.size == cartItem.size &&
                    item.selectedModifiers == cartItem.selectedModifiers
        }

        if (existingItem != null) {
            // Update quantity of existing item
            val updatedItem = existingItem.copy(quantity = existingItem.quantity + cartItem.quantity)
            cartDao.updateCartItem(updatedItem)
        } else {
            // Generate a truly unique ID for a new entry
            val newId = UUID.randomUUID().toString()
            cartDao.insertCartItem(cartItem.copy(id = newId))
        }
    }

    suspend fun updateCartItem(cartItem: CartItem) {
        cartDao.updateCartItem(cartItem)
    }

    suspend fun removeItemFromCart(cartItem: CartItem) {
        cartDao.deleteCartItem(cartItem)
    }

    suspend fun clearCart(userId: String) {
        cartDao.clearCart(userId)
    }

    /**
     * Observes the total count of items in the cart.
     */
    fun getCartItemCount(userId: String): Flow<Int> {
        return cartDao.getCartItemCount(userId)
    }
}