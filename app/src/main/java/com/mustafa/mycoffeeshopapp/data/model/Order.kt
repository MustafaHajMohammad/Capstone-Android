package com.mustafa.mycoffeeshopapp.data.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "orders")
@Parcelize
data class Order(
    @PrimaryKey
    val id: String = "",

    @ColumnInfo(name = "user_id")
    val userId: String = "",

    @ColumnInfo(name = "total_price")
    val totalPrice: Double = 0.0,

    @ColumnInfo(name = "status")
    val status: String = OrderStatus.PENDING.name,

    @ColumnInfo(name = "estimated_wait_time")
    val estimatedWaitTime: Int = 0,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null,

    @ColumnInfo(name = "order_number")
    val orderNumber: String = "",

    // Removed @Ignore so Room saves your list of coffee items
    val items: List<CartItem> = emptyList()
) : Parcelable {

    // This is ignored by Room but usable in your UI
    @Ignore
    val orderStatus: OrderStatus = try {
        OrderStatus.valueOf(status)
    } catch (e: IllegalArgumentException) {
        OrderStatus.PENDING
    }
}

enum class OrderStatus {
    PENDING,
    PREPARING,
    READY,
    COMPLETED,
    CANCELLED
}