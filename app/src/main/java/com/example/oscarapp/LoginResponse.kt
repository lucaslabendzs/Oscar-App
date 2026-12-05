package com.example.oscarapp

data class LoginResponse(
    //dados que o servidor envia de volta
    val usuarioId: Int,
    val token: Int,
    val mensagem: String? = null
)
