package com.mustafa.mycoffeeshopapp.data.local.dao

import androidx.room.*
import com.mustafa.mycoffeeshopapp.data.model.Order
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Query("SELECT * FROM orders WHERE user_id = :userId ORDER BY created_at DESC")
    fun getOrdersByUser(userId: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: String): Order?

    @Query("SELECT * FROM orders WHERE status IN (:statuses) ORDER BY created_at ASC")
    fun getActiveOrders(statuses: List<String>): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<Order>)

    @Update
    suspend fun updateOrder(order: Order)

    @Delete
    suspend fun deleteOrder(order: Order)

    @Query("DELETE FROM orders WHERE user_id = :userId")
    suspend fun clearOrdersForUser(userId: String)
}
