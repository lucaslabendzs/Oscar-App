package com.example.oscarapp

import com.google.gson.Gson
import retrofit2.Response

// Cria uma função extra direto na resposta do Retrofit, pra ler o erro que veio do servidor
fun <T> Response<T>.mensagemDeErro(padrao: String): String {
    val original = try {
        // Pega o texto bruto do erro, e usa o Gson pra transformar num objeto VotoResponse
        Gson().fromJson(errorBody()?.string(), VotoResponse::class.java)?.mensagem
    } catch (e: Exception) {
        null // Se o servidor mandou um erro estranho que não é JSON, não quebra o app e devolve nulo
    }
    // Tenta deixar a mensagem bonita pro usuário; se não vier nada, usa a mensagem padrão
    return traduzirMensagem(original) ?: padrao
}

// Troca os erros técnicos feios da API por avisos claros pro usuário entender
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
        else -> msg // Se não cair em nenhum caso acima, mostra o texto original mesmo
    }
}