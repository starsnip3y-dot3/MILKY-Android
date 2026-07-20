package com.s1ti.milky.data.remote

// Data yang diterima dari server jika login sukses
data class LoginResponse(
    val token: String,
    val user: UserData
)

data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val role: String // 'Admin' atau 'Kasir' sesuai skema database
)