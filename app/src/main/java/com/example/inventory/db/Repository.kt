package com.example.inventory.db

import android.content.Context
import com.example.inventory.model.InventoryItem

class Repository(context: Context) {
    private val dao = AppDatabase.getDatabase(context).inventoryDao()
    suspend fun getAll() = dao.getAll()
    suspend fun insert(item: InventoryItem) = dao.insert(item)
    suspend fun insertAll(items: List<InventoryItem>) = dao.insertAll(items)
    suspend fun clearAll() = dao.clearAll()
}
