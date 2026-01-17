package com.mustafa.mycoffeeshopapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mustafa.mycoffeeshopapp.data.local.dao.MenuDao
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenuRepository @Inject constructor(
    private val menuDao: MenuDao,
    private val firestore: FirebaseFirestore
) {
    fun getAllMenuItems(): Flow<List<MenuItem>> {
        return menuDao.getAllMenuItems()
            .catch { e ->
                // Handle error, return cached data if available
                emit(emptyList())
            }
    }

    fun getMenuItemsByCategory(category: String): Flow<List<MenuItem>> {
        return menuDao.getMenuItemsByCategory(category)
    }

    suspend fun getMenuItemById(id: String): MenuItem? {
        return menuDao.getMenuItemById(id)
    }

    suspend fun syncMenuFromFirestore() {
        try {
            val snapshot = firestore.collection("menu_items").get().await()
            val menuItems = snapshot.documents.map { doc ->
                doc.toObject(MenuItem::class.java)?.copy(id = doc.id)
                    ?: throw IllegalStateException("Failed to parse menu item")
            }
            if (menuItems.isNotEmpty()) {
                menuDao.insertMenuItems(menuItems)
            } else {
                // If Firestore is empty, seed with sample data
                seedSampleData()
            }
        } catch (e: Exception) {
            // If Firestore fails, check if local DB is empty and seed sample data
            val localItems = menuDao.getAllMenuItems().first()
            if (localItems.isEmpty()) {
                seedSampleData()
            }
        }
    }

    private suspend fun seedSampleData() {
        val sampleItems = com.mustafa.mycoffeeshopapp.data.util.SampleData.getSampleMenuItems()
        menuDao.insertMenuItems(sampleItems)
    }

    suspend fun refreshMenu() {
        syncMenuFromFirestore()
    }
}
