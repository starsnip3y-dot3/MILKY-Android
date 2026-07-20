package com.s1ti.milky.data.local

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.google.gson.JsonElement

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey 
    @SerializedName("_id") 
    val id: String, 
    
    @SerializedName("productName")
    val name: String,
    
    val price: Double,
    
    val stock: Int,
    
    @SerializedName("image")
    val imageUrl: String? = null,

    // ID kategori untuk filter & DB
    var categoryId: String = "",
    
    // Nama kategori untuk tampilan UI
    var categoryName: String? = null,

    // Menangkap field "category" mentah dari JSON (Bisa String ID atau Object)
    @Ignore
    @SerializedName("category")
    val rawCategory: JsonElement? = null
) {
    // Constructor manual untuk Room
    constructor(
        id: String,
        name: String,
        price: Double,
        stock: Int,
        imageUrl: String?,
        categoryId: String,
        categoryName: String?
    ) : this(id, name, price, stock, imageUrl, categoryId, categoryName, null)
}