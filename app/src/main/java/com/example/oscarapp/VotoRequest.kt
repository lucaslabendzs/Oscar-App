package com.example.oscarapp

data class VotoRequest(
    val usuarioId: Int,
    val valorToken: Int,
    val filmeId: String,
    val diretorId: String
)