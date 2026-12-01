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

            val tokenDigitado = tokenDigitadoStr.toIntOrNull()
            if (tokenDigitado == null || tokenDigitado !in 0..100) {
                etToken.error = "O token deve ser um número entre 0 e 100"
                etToken.requestFocus()
                return@setOnClickListener
            }

            pbConfirmar.visibility = View.VISIBLE
            btnEnviar.isEnabled = false

            lifecycleScope.launch {
                try {
                    val request = VotoRequest(
                        usuarioId = SessaoVotacao.usuarioId,
                        token = tokenDigitado,
                        filmeId = filme.id,
                        diretorId = diretor.id
                    )

                    val response = RetrofitClient.api.registrarVoto(request)
                    if (response.isSuccessful && response.body()?.sucesso == true) {
                        SessaoVotacao.votoConfirmado = true
                        atualizarTela()
                        mostrarAlerta(
                            "Voto Confirmado!",
                            response.body()?.mensagem ?: "Seus votos foram registrados com sucesso na Academia!"
                        )
                    } else {
                        btnEnviar.isEnabled = true
                        val msgErro = response.body()?.mensagem
                            ?: "Token inválido ou usuário já registrou voto anteriormente."
                        mostrarAlerta("Falha na Confirmação", msgErro)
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

    private fun atualizarTela() {
        val filme = SessaoVotacao.filmeVotado
        val diretor = SessaoVotacao.diretorVotado

        tvResumoFilme.text = if (filme != null) "${filme.nome} (${filme.genero})" else "Nenhum filme selecionado"
        tvResumoDiretor.text = diretor?.nome ?: "Nenhum diretor selecionado"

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

    private fun mostrarAlerta(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }
}