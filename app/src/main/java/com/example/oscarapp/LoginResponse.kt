package com.example.oscarapp

data class LoginResponse(
    val usuarioId: Int,
    val token: Int,
    val mensagem: String? = null
)
