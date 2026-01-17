package com.mustafa.mycoffeeshopapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mustafa.mycoffeeshopapp.data.local.dao.CartDao
import com.mustafa.mycoffeeshopapp.data.local.dao.MenuDao
import com.mustafa.mycoffeeshopapp.data.local.dao.OrderDao
import com.mustafa.mycoffeeshopapp.data.model.CartItem
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import com.mustafa.mycoffeeshopapp.data.model.Order

@Database(
    entities = [MenuItem::class, CartItem::class, Order::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun menuDao(): MenuDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "coffee_shop_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}