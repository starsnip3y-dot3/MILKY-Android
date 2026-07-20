package com.s1ti.milky

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.s1ti.milky.data.local.AppDatabase
import com.s1ti.milky.ui.cashier.CashierScreen
import com.s1ti.milky.ui.cashier.CashierViewModel
import com.s1ti.milky.data.local.ProductEntity
import com.s1ti.milky.data.remote.ApiService
import com.s1ti.milky.data.repository.ProductRepository
import com.s1ti.milky.ui.cashier.QrisDialog
import com.s1ti.milky.util.TokenManager
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.s1ti.milky.ui.LoginScreen
import kotlinx.coroutines.launch
import com.s1ti.milky.data.remote.LoginRequest
import com.s1ti.milky.data.remote.LoginResponse

import com.s1ti.milky.ui.cashier.PaymentScreen
import com.s1ti.milky.ui.cashier.CartScreen
import com.s1ti.milky.ui.cashier.HistoryScreen
import com.s1ti.milky.ui.cashier.ReceiptScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inisialisasi Database Room & TokenManager
        val db = AppDatabase.getDatabase(this)
        val tokenManager = TokenManager(this)

        // pakai http://10.0.2.2:4000/ jika memakai Emulator Android Studio
        val retrofit = Retrofit.Builder()
            .baseUrl("https://twins-pretender-tidiness.ngrok-free.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        // 3. Gabungkan ke dalam Repository & ViewModel
        val repository = ProductRepository(db.productDao(), apiService, tokenManager)
        val viewModel = CashierViewModel(repository)

        setContent {
            var currentScreen by remember { mutableStateOf("login") }
            var userRole by remember { mutableStateOf("") }
            var currentUserId by remember { mutableStateOf("") }
            val coroutineScope = rememberCoroutineScope()

            var showQris by remember { mutableStateOf(false) }
            val total by viewModel.grandTotal.collectAsState(0.0)

            when (currentScreen) {
                "login" -> {
                    LoginScreen(
                        onLoginClick = { email, password, onSuccess, onError ->
                            // Memanggil REST API backend secara Asynchronous
                            coroutineScope.launch {
                                try {
                                    val response = apiService.login(LoginRequest(email, password))
                                    if (response.isSuccessful && response.body() != null) {
                                        val loginBody = response.body()!!
                                        // Simpan token JWT ke TokenManager
                                        tokenManager.saveToken(loginBody.token)
                                        
                                        currentUserId = loginBody.user.id
                                        
                                        // PAKSA LOAD DATA SETELAH LOGIN BERHASIL
                                        viewModel.loadData()
                                        
                                        // Kirim role hasil response dari database ke callback
                                        onSuccess(loginBody.user.role)
                                    } else {
                                        onError("Email atau Password salah!")
                                    }
                                } catch (e: Exception) {
                                    onError("Gagal terhubung ke server: ${e.message}")
                                }
                            }
                        },
                        onLoginSuccess = { username, role ->
                            userRole = role
                            // Alur SRS: Filter halaman berdasarkan hak akses level user
                            if (role.equals("Kasir", ignoreCase = true)) {
                                currentScreen = "cashier"
                            } else if (role.equals("Admin", ignoreCase = true)) {
                                // currentScreen = "admin_dashboard" (jika sudah ada)
                                currentScreen = "cashier"
                            }
                        }
                    )
                }
                "cashier" -> {
                    CashierScreen(
                        viewModel = viewModel,
                        onCheckoutClick = { currentScreen = "cart" },
                        onHistoryClick = { currentScreen = "history" },
                        onLogoutClick = {
                            coroutineScope.launch {
                                tokenManager.clearToken()
                                viewModel.clearCart()
                                currentScreen = "login"
                            }
                        }
                    )
                }
                "cart" -> {
                    CartScreen(
                        viewModel = viewModel,
                        onBackClick = { currentScreen = "cashier" },
                        onPaymentClick = { currentScreen = "payment" },
                        onHistoryClick = { currentScreen = "history" }
                    )
                }
                "history" -> {
                    HistoryScreen(
                        viewModel = viewModel,
                        onTransactionClick = { currentScreen = "receipt" },
                        onBackToCashier = { currentScreen = "cashier" }
                    )
                }
                "receipt" -> {
                    ReceiptScreen(
                        viewModel = viewModel,
                        onClose = { currentScreen = "history" }
                    )
                }
                "payment" -> {
                    PaymentScreen(
                        viewModel = viewModel,
                        totalAmount = total,
                        userId = currentUserId,
                        onBackClick = { currentScreen = "cart" },
                        onPaymentSuccess = { id, amt, method ->
                            // Optional
                        },
                        onPrintClick = { tx ->
                            viewModel.selectTransaction(tx)
                            currentScreen = "receipt"
                        },
                        onCloseSuccess = {
                            viewModel.clearCart()
                            currentScreen = "history"
                        },
                        onNewOrder = {
                            viewModel.clearCart()
                            currentScreen = "cashier"
                        }
                    )
                }
            }
        }
    }
}