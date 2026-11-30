package com.example.oscarapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // No emulador Android, 10.0.2.2 acessa o localhost do PC.
    // Quando rodar no celular físico ou nuvem, troque pelo IP da rede ou URL pública.
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: OscarApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OscarApiService::class.java)
    }
}