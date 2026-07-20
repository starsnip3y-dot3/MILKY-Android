package com.s1ti.milky.data.remote

import com.s1ti.milky.data.local.ProductEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// Biarkan LoginRequest, TransactionItemDto, dan TransactionRequest di sini jika belum dipisah
data class TransactionItemDto(val product: String, val quantity: Int)
data class TransactionRequest(val user: String, val products: List<TransactionItemDto>)

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/products")
    suspend fun getProducts(@Header("Authorization") token: String): Response<List<ProductEntity>>

    @POST("api/transaction")
    suspend fun uploadTransaction(
        @Header("Authorization") token: String,
        @Body request: TransactionRequest
    ): Response<Unit>
}