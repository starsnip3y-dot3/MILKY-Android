//package com.s1ti.milky.data.repository
//
//import com.s1ti.milky.data.local.TransactionDao
//import com.s1ti.milky.data.local.entity.TransactionEntity
//import com.s1ti.milky.data.remote.ApiService
//import com.s1ti.milky.data.remote.TransactionRequest
//
//class TransactionRepository(
//    private val transactionDao: TransactionDao,
//    private val apiService: CocomelonApiService
//) {
//    // Fungsi untuk memproses transaksi kasir
//    suspend fun processTransaction(transaction: TransactionEntity) {
//        // 1. Simpan dulu ke database lokal (agar aman/tidak hilang)
//        transactionDao.insertTransaction(transaction)
//
//        // 2. Coba kirim ke server MongoDB
//        try {
//            val request = TransactionRequest(
//                // Sesuaikan field ini dengan data di TransactionEntity kamu
//                amount = transaction.totalAmount,
//                items = transaction.items
//            )
//            apiService.sendTransaction(request)
//        } catch (e: Exception) {
//            // Jika gagal kirim (offline), transaksi tetap tersimpan di database lokal
//            // Nanti bisa dibuat fitur 'Sync' untuk kirim ulang saat online
//        }
//    }
//
//    // Ambil riwayat transaksi dari database lokal
//    suspend fun getTransactionHistory() = transactionDao.getAllTransactions()
//}