// app/src/main/java/com/mustafa/mycoffeeshopapp/data/local/dao/CartDao.kt
package com.mustafa.mycoffeeshopapp.data.local.dao

import androidx.room.*
import com.mustafa.mycoffeeshopapp.data.model.CartItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {

    @Query("SELECT * FROM cart_items WHERE user_id = :userId")
    fun getCartItems(userId: String): Flow<List<CartItem>>

    @Query("SELECT * FROM cart_items WHERE id = :id")
    suspend fun getCartItemById(id: String): CartItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItem)

    @Update
    suspend fun updateCartItem(item: CartItem)

    @Delete
    suspend fun deleteCartItem(item: CartItem)

    @Query("DELETE FROM cart_items WHERE user_id = :userId")
    suspend fun clearCart(userId: String)

    @Query("SELECT COUNT(*) FROM cart_items WHERE user_id = :userId")
    fun getCartItemCount(userId: String): Flow<Int>
}
