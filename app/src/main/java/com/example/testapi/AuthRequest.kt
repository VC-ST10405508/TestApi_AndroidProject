package com.example.testapi

data class AuthResponse(
    val token: String? = null,
    val message: String? = null,
    val error: String? = null
)