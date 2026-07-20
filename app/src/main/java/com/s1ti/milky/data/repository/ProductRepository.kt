package com.s1ti.milky.data.repository

import android.util.Log
import com.s1ti.milky.data.local.ProductDao
import com.s1ti.milky.data.local.ProductEntity
import com.s1ti.milky.data.remote.ApiService
import com.s1ti.milky.data.remote.CategoryResponse
import com.s1ti.milky.data.remote.TransactionHistoryResponse
import com.s1ti.milky.data.remote.TransactionItemDto
import com.s1ti.milky.data.remote.TransactionRequest
import com.s1ti.milky.util.TokenManager

class ProductRepository(
    private val productDao: ProductDao,
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    private val TAG = "DEBUG_MILKY"

    suspend fun getRemoteCategories(): Result<List<CategoryResponse>> {
        return try {
            val token = tokenManager.getToken() ?: return Result.failure(Exception("Token tidak ditemukan"))
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.getCategories(authHeader)
            
            if (response.isSuccessful && response.body() != null) {
                val categories = response.body()?.categories ?: emptyList()
                Log.d(TAG, "Kategori Diterima dari API Category: ${categories.size}")
                Result.success(categories)
            } else {
                Log.e(TAG, "Gagal ambil kategori: ${response.code()}")
                Result.failure(Exception("Gagal ambil kategori"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getRemoteCategories: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getLocalProducts(): List<ProductEntity> = productDao.getAllProducts()

    suspend fun refreshProducts(): Result<Pair<List<ProductEntity>, List<CategoryResponse>>> {
        return try {
            val token = tokenManager.getToken() ?: return Result.failure(Exception("Login diperlukan"))
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            Log.d(TAG, "Memulai refresh produk dengan Token: $authHeader")
            val response = apiService.getProducts(authHeader)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val productsList = body.products ?: emptyList()
                val categoriesList = body.categories ?: emptyList()
                
                Log.d(TAG, "Response Berhasil! Produk: ${productsList.size}, Kategori dari API Product: ${categoriesList.size}")

                val processedProducts = productsList.map { product ->
                    val raw = product.rawCategory
                    var catId = ""
                    var catName: String? = null

                    if (raw != null) {
                        try {
                            if (raw.isJsonPrimitive) {
                                catId = raw.asString
                            } else if (raw.isJsonObject) {
                                val obj = raw.asJsonObject
                                catId = obj.get("_id")?.asString ?: ""
                                catName = obj.get("name")?.asString
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing category: ${e.message}")
                        }
                    }
                    
                    // Pastikan URL Gambar Absolut
                    var finalImageUrl = product.imageUrl
                    if (!finalImageUrl.isNullOrEmpty() && !finalImageUrl.startsWith("http")) {
                        val baseUrl = "https://twins-pretender-tidiness.ngrok-free.dev/"
                        finalImageUrl = if (baseUrl.endsWith("/") && finalImageUrl.startsWith("/")) {
                            baseUrl + finalImageUrl.substring(1)
                        } else if (!baseUrl.endsWith("/") && !finalImageUrl.startsWith("/")) {
                            "$baseUrl/$finalImageUrl"
                        } else {
                            baseUrl + finalImageUrl
                        }
                    }
                    
                    product.copy(
                        categoryId = catId, 
                        categoryName = catName,
                        imageUrl = finalImageUrl
                    )
                }
                
                if (processedProducts.isNotEmpty()) {
                    productDao.insertAll(processedProducts)
                    Log.d(TAG, "Berhasil simpan ${processedProducts.size} produk ke Room")
                }
                Result.success(Pair(processedProducts, categoriesList))
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "Error Response: ${response.code()} - $errorBody")
                Result.failure(Exception("Error server: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception refreshProducts: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun sendTransaction(userId: String, items: List<Pair<String, Int>>): Result<Unit> {
        return try {
            val token = tokenManager.getToken() ?: return Result.failure(Exception("Token tidak ditemukan."))
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            val transactionItems = items.map { (productId, qty) ->
                TransactionItemDto(product = productId, quantity = qty)
            }

            val request = TransactionRequest(user = userId, products = transactionItems)
            val response = apiService.uploadTransaction(authHeader, request)

            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Gagal mengirim transaksi"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchHistory(): Result<List<TransactionHistoryResponse>> {
        return try {
            val token = tokenManager.getToken() ?: return Result.failure(Exception("Token tidak ditemukan"))
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.getTransactions(authHeader)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal ambil riwayat: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
