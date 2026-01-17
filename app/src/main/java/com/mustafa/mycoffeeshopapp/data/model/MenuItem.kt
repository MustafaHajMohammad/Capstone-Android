package com.mustafa.mycoffeeshopapp.data.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "menu_items")
@Parcelize
data class MenuItem(
    @PrimaryKey
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "", // coffee, tea, pastry, etc.
    val imageUrl: String = "",

    // IMPORTANT: must match your DAO queries "WHERE inStock = 1"
    @ColumnInfo(name = "inStock")
    val inStock: Boolean = true,

    val modifiers: List<Modifier> = emptyList(),

    @ColumnInfo(name = "available_sizes")
    val availableSizes: List<String> = listOf("Small", "Medium", "Large"),

    val tags: List<String> = emptyList() // e.g., "hot", "cold", "sweet", "caffeinated"
) : Parcelable

@Parcelize
data class Modifier(
    val id: String = "",
    val name: String = "",
    val type: ModifierType = ModifierType.MILK,
    val options: List<String> = emptyList(),
    val additionalPrice: Double = 0.0
) : Parcelable

enum class ModifierType {
    MILK, // Whole, Skim, Almond, Oat, Soy
    SUGAR, // None, Low, Medium, High
    TEMPERATURE, // Hot, Cold, Iced
    EXTRA // Espresso shot, Whipped cream, etc.
}
