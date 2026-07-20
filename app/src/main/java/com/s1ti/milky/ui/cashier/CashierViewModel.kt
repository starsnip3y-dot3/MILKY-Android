package com.s1ti.milky.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s1ti.milky.data.local.ProductEntity
import com.s1ti.milky.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class CartItem(val product: ProductEntity, val quantity: Int)

class CashierViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    val products = MutableStateFlow<List<ProductEntity>>(emptyList())
    val isLoading = MutableStateFlow(false)
    val errorMessage = MutableStateFlow<String?>(null)

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    // Operasi Matematika Kasir
    val subtotal = _cartItems.map { item -> item.sumOf { it.product.price * it.quantity } }
    val tax = subtotal.map { it * 0.11 } // PPN 11%
    val grandTotal = combine(subtotal, tax) { sub, tx -> sub + tx }

    init {
        loadProducts()
    }

    // Mengambil data produk (Lokal dulu, lalu coba sync ke server)
    fun loadProducts() {
        viewModelScope.launch {
            isLoading.value = true

            // 1. Tampilkan data dari Room DB lokal terlebih dahulu
            val localData = repository.getLocalProducts()
            if (localData.isNotEmpty()) {
                products.value = localData
            }

            // 2. Coba sync dengan server di background
            val result = repository.refreshProducts()
            result.onSuccess { updatedProducts ->
                products.value = updatedProducts
                errorMessage.value = null
            }.onFailure { exception ->
                if (localData.isEmpty()) {
                    errorMessage.value = "Gagal memuat produk: ${exception.message}"
                }
            }

            isLoading.value = false
        }
    }

    fun addToCart(product: ProductEntity) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            current[index] = current[index].copy(quantity = current[index].quantity + 1)
        } else {
            current.add(CartItem(product, 1))
        }
        _cartItems.value = current
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    // Mengirimkan Transaksi ke Server saat Tombol Bayar di-klik
    fun submitTransaction(userId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val currentCart = _cartItems.value
            if (currentCart.isEmpty()) return@launch

            val payloadItems = currentCart.map { Pair(it.product.id, it.quantity) }
            val result = repository.sendTransaction(userId, payloadItems)

            result.onSuccess {
                clearCart()
                onSuccess()
            }.onFailure { exception ->
                onError(exception.message ?: "Terjadi kesalahan saat transaksi.")
            }
        }
    }
}