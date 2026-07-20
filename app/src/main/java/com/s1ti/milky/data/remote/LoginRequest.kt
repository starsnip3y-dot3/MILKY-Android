package com.s1ti.milky.data.remote

// Data yang dikirim ke server Node.js
data class LoginRequest(
    val email: String,       // Menggunakan email sesuai skema Mongoose
    val password: String
)