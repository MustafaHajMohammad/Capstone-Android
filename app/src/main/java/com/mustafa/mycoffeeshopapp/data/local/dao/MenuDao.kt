package com.mustafa.mycoffeeshopapp.data.local.dao

import androidx.room.*
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Query("SELECT * FROM menu_items WHERE inStock = 1")
    fun getAllMenuItems(): Flow<List<MenuItem>>

    @Query("SELECT * FROM menu_items WHERE id = :id")
    suspend fun getMenuItemById(id: String): MenuItem?

    @Query("SELECT * FROM menu_items WHERE category = :category AND inStock = 1")
    fun getMenuItemsByCategory(category: String): Flow<List<MenuItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItem>)

    @Update
    suspend fun updateMenuItem(item: MenuItem)

    @Delete
    suspend fun deleteMenuItem(item: MenuItem)

    @Query("DELETE FROM menu_items")
    suspend fun clearAll()
}
