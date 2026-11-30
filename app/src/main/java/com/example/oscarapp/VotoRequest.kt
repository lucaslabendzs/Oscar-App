package com.example.oscarapp

data class VotoRequest(
    val usuarioId: Int,
    val token: Int,
    val filmeId: String,
    val diretorId: String
)
