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

class MainActivity : ComponentActivity() {
    private val cashierViewModel: CashierViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inisialisasi Database Room & TokenManager
        val db = AppDatabase.getDatabase(this)
        val tokenManager = TokenManager(this)

        // Gunakan http://10.0.2.2:4000/ jika memakai Emulator Android Studio
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:4000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        // 3. Gabungkan ke dalam Repository & ViewModel
        val repository = ProductRepository(db.productDao(), apiService, tokenManager)
        val viewModel = CashierViewModel(repository)

        setContent {
            var currentScreen by remember { mutableStateOf("login") }
            var userRole by remember { mutableStateOf("") }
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
                                        // Kirim role hasil response dari database ke callback[cite: 1]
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
                            // Alur SRS: Filter halaman berdasarkan hak akses level user[cite: 1]
                            if (role == "Kasir") {
                                currentScreen = "cashier"
                            } else if (role == "Admin") {
                                // currentScreen = "admin_dashboard" (jika sudah ada)
                                currentScreen = "cashier"
                            }
                        }
                    )
                }
                "cashier" -> {
                    // ... Kode CashierScreen kamu yang sebelumnya ...
                }
            }
        }
    }
}