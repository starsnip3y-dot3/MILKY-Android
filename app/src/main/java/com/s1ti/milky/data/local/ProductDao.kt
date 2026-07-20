package com.s1ti.milky.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.s1ti.milky.data.local.ProductEntity

@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    suspend fun getAllProducts(): List<ProductEntity>

    @Upsert
    suspend fun insertAll(products: List<ProductEntity>)
}