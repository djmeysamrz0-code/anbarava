package com.example.inventory.db

import androidx.room.*
import com.example.inventory.model.InventoryItem

@Dao
interface InventoryDao {
    @Query("SELECT * FROM items ORDER BY name")
    suspend fun getAll(): List<InventoryItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: InventoryItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InventoryItem>)

    @Delete
    suspend fun delete(item: InventoryItem)

    @Query("DELETE FROM items")
    suspend fun clearAll()
}
