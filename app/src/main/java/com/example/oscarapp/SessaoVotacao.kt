package com.example.oscarapp

object SessaoVotacao {
    var usuarioId: Int = -1
    var tokenServidor: Int = -1
    var filmeVotado: Filme? = null
    var diretorVotado: Diretor? = null
    var votoConfirmado: Boolean = false

    fun limpar() {
        usuarioId = -1
        tokenServidor = -1
        filmeVotado = null
        diretorVotado = null
        votoConfirmado = false
    }
}