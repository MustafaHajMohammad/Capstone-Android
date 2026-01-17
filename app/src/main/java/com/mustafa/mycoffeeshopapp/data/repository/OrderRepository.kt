package com.mustafa.mycoffeeshopapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mustafa.mycoffeeshopapp.data.local.dao.OrderDao
import com.mustafa.mycoffeeshopapp.data.model.Order
import com.mustafa.mycoffeeshopapp.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(
    private val orderDao: OrderDao,
    private val firestore: FirebaseFirestore
) {
    fun getOrdersByUser(userId: String): Flow<List<Order>> {
        return orderDao.getOrdersByUser(userId)
    }

    suspend fun getOrderById(id: String): Order? {
        return orderDao.getOrderById(id)
    }

    fun getActiveOrders(): Flow<List<Order>> {
        val activeStatuses = listOf(
            OrderStatus.PENDING.name,
            OrderStatus.PREPARING.name,
            OrderStatus.READY.name
        )
        return orderDao.getActiveOrders(activeStatuses)
    }

    suspend fun createOrder(order: Order): Result<Order> {
        return try {
            // Generate order number
            val orderNumber = "ORD-${System.currentTimeMillis()}"
            val orderWithNumber = order.copy(
                id = order.id.ifEmpty { System.currentTimeMillis().toString() },
                orderNumber = orderNumber
            )

            // Save to Firestore
            firestore.collection("orders")
                .document(orderWithNumber.id)
                .set(orderWithNumber)
                .await()

            // Save to Room
            orderDao.insertOrder(orderWithNumber)
            Result.success(orderWithNumber)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        val order = orderDao.getOrderById(orderId) ?: return
        val updatedOrder = order.copy(status = status.name)
        orderDao.updateOrder(updatedOrder)

        // Sync with Firestore
        try {
            firestore.collection("orders")
                .document(orderId)
                .update("status", status.name)
                .await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun syncOrdersFromFirestore(userId: String) {
        try {
            val snapshot = firestore.collection("orders")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.documents.forEach { doc ->
                val order = doc.toObject(Order::class.java)?.copy(id = doc.id)
                if (order != null) {
                    orderDao.insertOrder(order)
                }
            }
        } catch (e: Exception) {
            // Handle error
        }
    }
}
