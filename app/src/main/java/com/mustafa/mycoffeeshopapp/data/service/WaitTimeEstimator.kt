package com.mustafa.mycoffeeshopapp.data.service

import com.mustafa.mycoffeeshopapp.data.model.Order
import com.mustafa.mycoffeeshopapp.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaitTimeEstimator @Inject constructor() {
    
    /**
     * Calculate estimated wait time using AI logic:
     * WaitTime = (CurrentOrders × 3mins) + BaristaEfficiency
     * 
     * BaristaEfficiency factors:
     * - Rush hour (8-10 AM, 12-2 PM): +5 minutes
     * - Normal hours: base 3 minutes per order
     * - Off-peak hours: -1 minute per order
     */
    suspend fun estimateWaitTime(
        activeOrders: List<Order>
    ): Int {
        val currentTime = java.util.Calendar.getInstance()
        val hour = currentTime.get(java.util.Calendar.HOUR_OF_DAY)
        
        // Base time per order (in minutes)
        val baseTimePerOrder = 3
        
        // Calculate rush hour multiplier
        val isRushHour = hour in 8..9 || hour in 12..13
        val baristaEfficiency = when {
            isRushHour -> 5 // Rush hour penalty
            hour < 8 || hour > 18 -> -1 // Off-peak bonus
            else -> 0 // Normal hours
        }
        
        // Count pending and preparing orders
        val activeOrderCount = activeOrders.count { 
            it.orderStatus == OrderStatus.PENDING || it.orderStatus == OrderStatus.PREPARING 
        }
        
        // Calculate wait time
        val waitTime = (activeOrderCount * baseTimePerOrder) + baristaEfficiency
        
        // Minimum wait time is 2 minutes (even if no orders)
        return maxOf(2, waitTime)
    }

    /**
     * Get real-time wait time estimate with order repository
     */
    suspend fun getCurrentWaitTime(
        orderRepository: com.mustafa.mycoffeeshopapp.data.repository.OrderRepository
    ): Int {
        val activeOrders = orderRepository.getActiveOrders().first()
        return estimateWaitTime(activeOrders)
    }
}
