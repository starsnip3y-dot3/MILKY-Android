package com.s1ti.milky.data.repository

import com.s1ti.milky.data.local.ProductDao
import com.s1ti.milky.data.local.ProductEntity
import com.s1ti.milky.data.remote.ApiService
import com.s1ti.milky.data.remote.TransactionItemDto
import com.s1ti.milky.data.remote.TransactionRequest
import com.s1ti.milky.util.TokenManager

class ProductRepository(
    private val productDao: ProductDao,
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    // 1. Ambil data produk dari DB lokal (Instant/Offline)
    suspend fun getLocalProducts(): List<ProductEntity> {
        return productDao.getAllProducts()
    }

    // 2. Refresh/Sync data dari Server MongoDB ke Room Lokal
    suspend fun refreshProducts(): Result<List<ProductEntity>> {
        return try {
            val token = tokenManager.getToken()
                ?: return Result.failure(Exception("Token JWT tidak ditemukan. Silakan login kembali."))

            val response = apiService.getProducts(token)

            if (response.isSuccessful && response.body() != null) {
                val remoteProducts = response.body()!!
                // Simpan/Timpa produk terbaru ke Room DB lokal
                productDao.insertAll(remoteProducts)
                Result.success(remoteProducts)
            } else {
                Result.failure(Exception("Gagal mengambil data dari server: ${response.code()}"))
            }
        } catch (e: Exception) {
            // Jika koneksi internet mati/offline, anggap gagal sync dan pakai data lokal
            Result.failure(e)
        }
    }

    // 3. Kirim Transaksi Penjualan ke Backend MongoDB
    suspend fun sendTransaction(userId: String, items: List<Pair<String, Int>>): Result<Unit> {
        return try {
            val token = tokenManager.getToken()
                ?: return Result.failure(Exception("Token JWT tidak ditemukan."))

            // Map list (productId, quantity) ke DTO
            val transactionItems = items.map { (productId, qty) ->
                TransactionItemDto(product = productId, quantity = qty)
            }

            val request = TransactionRequest(user = userId, products = transactionItems)
            val response = apiService.uploadTransaction(token, request)

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal mengirim transaksi: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}