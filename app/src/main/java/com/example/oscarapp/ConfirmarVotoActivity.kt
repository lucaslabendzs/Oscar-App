package com.example.oscarapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ConfirmarVotoActivity : AppCompatActivity() {

    private lateinit var tvStatusBloqueio: TextView
    private lateinit var tvResumoFilme: TextView
    private lateinit var tvResumoDiretor: TextView
    private lateinit var etToken: EditText
    private lateinit var btnEnviar: MaterialButton
    private lateinit var pbConfirmar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Puxa o desenho da tela  pra cá
        setContentView(R.layout.activity_confirmar_voto)

        tvStatusBloqueio = findViewById(R.id.tvStatusBloqueio)
        tvResumoFilme = findViewById(R.id.tvResumoFilme)
        tvResumoDiretor = findViewById(R.id.tvResumoDiretor)
        etToken = findViewById(R.id.etTokenConfirmacao)
        btnEnviar = findViewById(R.id.btnEnviarVotoDefinitivo)
        pbConfirmar = findViewById(R.id.pbConfirmarVoto)
        val btnVoltar = findViewById<MaterialButton>(R.id.btnVoltarConfirmar)

        atualizarTela()

        btnVoltar.setOnClickListener { finish() }

        btnEnviar.setOnClickListener {
            // Se o voto já foi enviado antes, não faz mais nada e para o clique aqui
            if (SessaoVotacao.votoConfirmado) return@setOnClickListener

            val filme = SessaoVotacao.filmeVotado
            val diretor = SessaoVotacao.diretorVotado
            val tokenDigitadoStr = etToken.text.toString().trim()

            if (filme == null) {
                mostrarAlerta("Atenção", "Você ainda não selecionou um Filme!")
                return@setOnClickListener
            }

            if (diretor == null) {
                mostrarAlerta("Atenção", "Você ainda não selecionou um Diretor!")
                return@setOnClickListener
            }

            if (tokenDigitadoStr.isEmpty()) {
                etToken.error = "Informe o token de votação"
                etToken.requestFocus()
                return@setOnClickListener
            }
            // Tenta transformar o que foi digitado em número inteiro (se digitou letra, vira null)
            val tokenDigitado = tokenDigitadoStr.toIntOrNull()
            if (tokenDigitado == null || tokenDigitado !in 0..100) {
                etToken.error = "O token deve ser um número entre 0 e 100"
                etToken.requestFocus()
                return@setOnClickListener
            }
            // Agora mostra a rodinha carregando e trava o botão pra não clicar 2 vezes
            pbConfirmar.visibility = View.VISIBLE
            btnEnviar.isEnabled = false

            // Abre uma tarefa em segundo plano pra falar com a internet sem travar a tela do celular
            lifecycleScope.launch {
                try {
                    // Monta o pacote de dados que a API espera receber
                    val request = VotoRequest(
                        usuarioId = SessaoVotacao.usuarioId,
                        valorToken = tokenDigitado,
                        filmeId = filme.id,
                        diretorId = diretor.id
                    )
                    // Manda o voto pro servidor e espera a resposta
                    val response = RetrofitClient.api.registrarVoto(request)

                    if (response.isSuccessful) {
                        SessaoVotacao.votoConfirmado = true
                        atualizarTela()

                        val textoBruto = response.body()?.string()
                        val mensagem = try {
                            org.json.JSONObject(textoBruto ?: "")
                                .optString("mensagem", "")
                                .ifBlank { null }
                        } catch (e: Exception) {
                            null
                        } ?: "Seus votos foram registrados com sucesso na Academia!"

                        mostrarAlerta("Voto Confirmado!", mensagem)
                    }

                    } else {
                        // O servidor respondeu, mas recusou o voto (ex: token errado ou já votou antes)
                        btnEnviar.isEnabled = true
                        mostrarAlerta(
                            "Falha na Confirmação",
                            response.mensagemDeErro("Token inválido ou usuário já registrou voto anteriormente.")
                        )
                    }
                } catch (e: Exception) {
                    btnEnviar.isEnabled = true
                    mostrarAlerta("Erro de Conexão", "Não foi possível comunicar com o servidor: ${e.message}")
                } finally {
                    pbConfirmar.visibility = View.GONE
                }
            }
        }
    }

    // Função que preenche os textos da tela e trava tudo se o voto já estiver confirmado
    private fun atualizarTela() {
        val filme = SessaoVotacao.filmeVotado
        val diretor = SessaoVotacao.diretorVotado

        // Se escolheu filme mostra nome e gênero, senão avisa que tá vazio
        tvResumoFilme.text = if (filme != null) "${filme.nome} (${filme.genero})" else "Nenhum filme selecionado"
        tvResumoDiretor.text = diretor?.nome ?: "Nenhum diretor selecionado"

        // Se o voto já foi confirmado, deixa a tela toda bloqueada em modo "só leitura"
        if (SessaoVotacao.votoConfirmado) {
            tvStatusBloqueio.text = "Voto já confirmado! Edição bloqueada."
            tvStatusBloqueio.setTextColor(Color.parseColor("#059669"))
            etToken.isEnabled = false
            etToken.setText(SessaoVotacao.tokenServidor.toString())
            btnEnviar.isEnabled = false
            btnEnviar.text = "Voto Já Confirmado"
            btnEnviar.setBackgroundColor(Color.parseColor("#9CA3AF"))
        }
    }

    // Função pronta só pra não ter que ficar repetindo código toda hora que precisar abrir um aviso na tela
    private fun mostrarAlerta(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }
}