package com.s1ti.milky.data.remote

import com.google.gson.annotations.SerializedName
import com.s1ti.milky.data.local.ProductEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// --- Request & Response DTOs ---

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val user: UserData
)

data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val role: String? = null
)

data class CategoryResponse(
    @SerializedName("_id")
    val id: String,
    @SerializedName("name", alternate = ["categoryName", "title"])
    val name: String? = null
)

data class CategoryInfo(
    @SerializedName("_id") val id: String,
    val name: String? = null
)

// Wrapper khusus API Product (Prioritas "data" adalah Products)
data class ProductResponse(
    @SerializedName("products", alternate = ["data", "items"])
    val products: List<ProductEntity>?,
    @SerializedName("categories", alternate = ["category", "categoryList"])
    val categories: List<CategoryResponse>? = null
)

// Wrapper khusus API Category (Prioritas "data" adalah Categories)
data class CategoryResponseWrapper(
    @SerializedName("categories", alternate = ["data", "category", "items"])
    val categories: List<CategoryResponse>?
)

data class TransactionItemDto(
    val product: String, 
    val quantity: Int
)

data class TransactionRequest(
    val user: String, 
    val products: List<TransactionItemDto>
)

// --- API Service Interface ---

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/products")
    suspend fun getProducts(
        @Header("Authorization") token: String,
        @Header("ngrok-skip-browser-warning") skipWarning: String = "69420"
    ): Response<ProductResponse>

    @GET("api/category")
    suspend fun getCategories(
        @Header("Authorization") token: String,
        @Header("ngrok-skip-browser-warning") skipWarning: String = "69420"
    ): Response<CategoryResponseWrapper>

    @POST("api/transaction")
    suspend fun uploadTransaction(
        @Header("Authorization") token: String,
        @Body request: TransactionRequest,
        @Header("ngrok-skip-browser-warning") skipWarning: String = "69420"
    ): Response<Unit>
}