package com.example.oscarapp

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url
import retrofit2.Response
import okhttp3.ResponseBody

interface OscarApiService {
    @GET
    suspend fun getFilmes(@Url url: String = "http://200.236.3.97/filme.json"): List<Filme>

    @GET
    suspend fun getDiretores(@Url url: String = "http://200.236.3.97/diretor.json"): List<Diretor>

    @POST("api/auth/login")
    suspend fun autenticar(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/votos/votar")
    suspend fun registrarVoto(@Body request: VotoRequest): Response<ResponseBody>


}