package com.example.inventory.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sku: String,
    val name: String,
    val count: Int
)
