package com.example.oscarapp

import com.google.gson.Gson
import retrofit2.Response

fun <T> Response<T>.mensagemDeErro(padrao: String): String {
    val original = try {
        Gson().fromJson(errorBody()?.string(), VotoResponse::class.java)?.mensagem
    } catch (e: Exception) {
        null
    }
    return traduzirMensagem(original) ?: padrao
}

private fun traduzirMensagem(msg: String?): String? {
    if (msg == null) return null
    return when {
        msg.contains("unique result", ignoreCase = true) ->
            "Houve um conflito com o seu token. Saia, faça login novamente e tente votar outra vez."
        msg.contains("já utilizado", ignoreCase = true) ->
            "Este token já foi utilizado."
        msg.contains("já realizou o voto", ignoreCase = true) ->
            "Você já votou. Cada usuário pode votar apenas uma vez."
        msg.contains("não pertence", ignoreCase = true) ->
            "Token incorreto. Confira o número exibido na tela de boas-vindas."
        msg.contains("não encontrado", ignoreCase = true) ->
            "Usuário não encontrado. Faça login novamente."
        else -> msg
    }
}