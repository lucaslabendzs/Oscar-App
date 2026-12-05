package com.example.oscarapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit


object RetrofitClient {
    // Endereço raiz do backend hospedado no Railway
    private const val BASE_URL = "https://sistema-central-oscar-production.up.railway.app/"

    // Configura o carteiro (OkHttp) dando até 30 segundos de paciência pra conectar e ler a resposta
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    //faz isso aqui só ser montado na memória na primeira vez que alguém realmente usar o RetrofitClient.api
    val api: OscarApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            // Plugando o Gson pra converter automaticamente JSON <-> objetos Kotlin
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            // Pega a nossa interface OscarApiService e gera o código real que faz as chamadas HTTP
            .create(OscarApiService::class.java)
    }
}