package com.s1ti.milky.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s1ti.milky.data.local.ProductEntity
import com.s1ti.milky.data.repository.ProductRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import android.util.Log

data class CartItem(val product: ProductEntity, val quantity: Int)

data class TransactionHistory(
    val id: String,
    val date: String,
    val time: String,
    val total: Double,
    val items: List<CartItem>,
    val cashReceived: Double = 0.0,
    val customerName: String = "Pelanggan"
)

class CashierViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _allProducts = MutableStateFlow<List<ProductEntity>>(emptyList())
    val products = MutableStateFlow<List<ProductEntity>>(emptyList())
    
    private val _allCategories = MutableStateFlow<Map<String, String>>(emptyMap()) // ID to Name

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("Semua Kategori")
    
    val isLoading = MutableStateFlow(false)
    val errorMessage = MutableStateFlow<String?>(null)

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    // History & Receipt
    private val _history = MutableStateFlow<List<TransactionHistory>>(emptyList())
    val history = _history.asStateFlow()

    private val _selectedTransaction = MutableStateFlow<TransactionHistory?>(null)
    val selectedTransaction = _selectedTransaction.asStateFlow()

    val cartCount = _cartItems.map { it.sumOf { item -> item.quantity } }
    val subtotal = _cartItems.map { items -> items.sumOf { it.product.price * it.quantity } }
    val tax = subtotal.map { it * 0.11 }
    val grandTotal = combine(subtotal, tax) { sub, tx -> sub + tx }

    val categories = _allCategories.map { map ->
        listOf("Semua Kategori") + map.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("Semua Kategori"))

    init {
        loadData()
        loadHistory() // Load dummy history
        
        viewModelScope.launch {
            combine(_allProducts, searchQuery, selectedCategory, _allCategories) { all, query, selectedCatName, catMap ->
                all.filter { product ->
                    val matchesQuery = product.name.contains(query, ignoreCase = true)
                    val productCatName = catMap[product.categoryId] ?: product.categoryName ?: "Tanpa Kategori"
                    val matchesCategory = selectedCatName == "Semua Kategori" || productCatName == selectedCatName
                    matchesQuery && matchesCategory
                }
            }.collect { filtered ->
                products.value = filtered
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            isLoading.value = true
            
            // 1. Ambil Kategori Terlebih Dahulu
            repository.getRemoteCategories().onSuccess { cats ->
                if (cats.isNotEmpty()) {
                    val catMap = cats.associate { it.id to (it.name ?: "Kategori ${it.id.takeLast(4)}") }
                    _allCategories.value = catMap
                }
            }

            // 2. Tampilkan data dari Room DB lokal
            val localData = repository.getLocalProducts()
            if (localData.isNotEmpty()) {
                _allProducts.value = localData
            }

            // 3. Sync produk dengan server
            val result = repository.refreshProducts()
            result.onSuccess { (updatedProducts, updatedCategories) ->
                // Gabungkan kategori dari hasil refresh secara aman
                val newCategoriesMap = mutableMapOf<String, String>()
                
                // Dari list kategori terpisah
                updatedCategories.forEach { 
                    newCategoriesMap[it.id] = it.name ?: "Kategori ${it.id.takeLast(4)}"
                }
                
                // Dari hasil populate produk
                updatedProducts.forEach { product ->
                    if (product.categoryId.isNotEmpty()) {
                        val existingName = newCategoriesMap[product.categoryId]
                        newCategoriesMap[product.categoryId] = product.categoryName ?: existingName ?: "Kategori ${product.categoryId.takeLast(4)}"
                    }
                }
                
                if (newCategoriesMap.isNotEmpty()) {
                    Log.d("DEBUG_MILKY", "Menambah kategori baru: ${newCategoriesMap.values}")
                    _allCategories.update { current -> current + newCategoriesMap }
                }

                if (updatedProducts.isNotEmpty()) {
                    _allProducts.value = updatedProducts
                }
            }.onFailure { exception ->
                if (_allProducts.value.isEmpty()) {
                    errorMessage.value = "Gagal memuat: ${exception.message}"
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

    fun removeFromCart(product: ProductEntity) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            val updatedQuantity = current[index].quantity - 1
            if (updatedQuantity > 0) {
                current[index] = current[index].copy(quantity = updatedQuantity)
            } else {
                current.removeAt(index)
            }
            _cartItems.value = current
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun loadHistory() {
        viewModelScope.launch {
            isLoading.value = true
            repository.fetchHistory().onSuccess { response ->
                // Sort by createdAt descending (newest first)
                val sortedResponse = response.sortedByDescending { it.createdAt }
                
                val mappedHistory = sortedResponse.mapIndexed { index, res ->
                    val datePart = res.createdAt.take(10) // YYYY-MM-DD
                    val timePart = if (res.createdAt.length >= 16) res.createdAt.substring(11, 16) else "00:00"
                    
                    // Kita gunakan format Transaksi N (berdasarkan urutan terbaru)
                    // Atau jika ingin urutan asli dari database bisa gunakan index dari total
                    val displayIndex = sortedResponse.size - index

                    TransactionHistory(
                        id = String.format("#%03d", displayIndex), // Format #001, #002, dst
                        date = datePart,
                        time = timePart,
                        total = res.total,
                        items = emptyList(),
                        cashReceived = res.total,
                        customerName = res.customerName ?: "Pelanggan"
                    )
                }
                _history.value = mappedHistory
            }.onFailure {
                Log.e("DEBUG_MILKY", "Gagal load history: ${it.message}")
            }
            isLoading.value = false
        }
    }

    fun selectTransaction(transaction: TransactionHistory) {
        _selectedTransaction.value = transaction
    }

    fun submitTransaction(userId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val currentCart = _cartItems.value
            if (currentCart.isEmpty()) return@launch

            val payloadItems = currentCart.map { Pair(it.product.id, it.quantity) }
            val result = repository.sendTransaction(userId, payloadItems)

            result.onSuccess {
                // Jangan panggil clearCart() di sini agar data struk bisa dibaca di PaymentScreen
                loadHistory() // Segarkan riwayat setelah transaksi sukses
                onSuccess()
            }.onFailure { exception ->
                onError(exception.message ?: "Terjadi kesalahan saat transaksi.")
            }
        }
    }
}