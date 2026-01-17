// app/src/main/java/com/mustafa/mycoffeeshopapp/data/model/CartItem.kt
package com.mustafa.mycoffeeshopapp.data.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "cart_items")
@Parcelize
data class CartItem(
    @PrimaryKey
    val id: String = "",

    @ColumnInfo(name = "menu_item_id")
    val menuItemId: String = "",

    @ColumnInfo(name = "menu_item_name")
    val menuItemName: String = "",

    val quantity: Int = 1,
    val size: String = "Medium",

    @ColumnInfo(name = "selected_modifiers")
    val selectedModifiers: Map<String, String> = emptyMap(),

    val price: Double = 0.0,

    @ColumnInfo(name = "user_id")
    val userId: String = ""
) : Parcelable {
    val totalPrice: Double
        get() = price * quantity
}
