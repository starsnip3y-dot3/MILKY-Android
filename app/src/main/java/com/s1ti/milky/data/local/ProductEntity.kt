package com.s1ti.milky.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String, // String to match MongoDB _id format perfectly
    val name: String,
    val price: Double,
    val categoryId: String,
    val stock: Int
)