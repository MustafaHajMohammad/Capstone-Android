package com.mustafa.mycoffeeshopapp.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mustafa.mycoffeeshopapp.data.model.CartItem
import com.mustafa.mycoffeeshopapp.data.model.Modifier
import java.util.Date

class Converters {
    private val gson = Gson()

    // 1. CRITICAL: Date/Timestamp Converters (Usually the cause of the error)
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    // 2. Modifier List
    @TypeConverter
    fun fromModifierList(value: List<Modifier>?): String = gson.toJson(value ?: emptyList<Modifier>())

    @TypeConverter
    fun toModifierList(value: String?): List<Modifier> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<Modifier>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    // 3. String List
    @TypeConverter
    fun fromStringList(value: List<String>?): String = gson.toJson(value ?: emptyList<String>())

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    // 4. String Map
    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String = gson.toJson(value ?: emptyMap<String, String>())

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String> {
        if (value.isNullOrEmpty()) return emptyMap()
        val mapType = object : TypeToken<Map<String, String>>() {}.type
        return gson.fromJson(value, mapType) ?: emptyMap()
    }

    // 5. CartItem List
    @TypeConverter
    fun fromCartItemList(value: List<CartItem>?): String = gson.toJson(value ?: emptyList<CartItem>())

    @TypeConverter
    fun toCartItemList(value: String?): List<CartItem> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<CartItem>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }
}