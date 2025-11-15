package com.example.hostelhive

data class LoginResponse(
    val token: String,
    val expiresIn: Long
)