package com.example.oscarapp

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url
import retrofit2.Response
import okhttp3.ResponseBody

// Interface onde a gente mapeia todas as rotas/endpoints que o app vai chamar na internet usando o Retrofit
interface OscarApiService {

    // Busca a lista de filmes. O @Url permite passar um endereço fixo completo, ignorando a URL base do servidor principal
    @GET
    suspend fun getFilmes(@Url url: String = "http://200.236.3.97/filme.json"): List<Filme>

    // Mesma ideia de cima, mas puxando o arquivo JSON com os diretores
    @GET
    suspend fun getDiretores(@Url url: String = "http://200.236.3.97/diretor.json"): List<Diretor>

    // Manda um POST pra rota de login levando o LoginRequest no corpo (@Body) e devolve o status + LoginResponse
    @POST("api/auth/login")
    suspend fun autenticar(@Body request: LoginRequest): Response<LoginResponse>

    // Envia o voto definitivo. Usa ResponseBody no retorno porque o servidor responde só com um texto simples em vez de JSON
    @POST("api/votos/votar")
    suspend fun registrarVoto(@Body request: VotoRequest): Response<ResponseBody>
}