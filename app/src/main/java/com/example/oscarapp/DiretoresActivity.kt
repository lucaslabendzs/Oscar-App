package com.example.oscarapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class DiretoresActivity : AppCompatActivity() {

    private var listaDiretores: List<Diretor> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diretores)

        val pbDiretores = findViewById<ProgressBar>(R.id.pbDiretores)
        val rgDiretores = findViewById<RadioGroup>(R.id.rgDiretores)
        val btnConfirmar = findViewById<MaterialButton>(R.id.btnConfirmarDiretor)
        val btnVoltar = findViewById<MaterialButton>(R.id.btnVoltarDiretores)

        btnVoltar.setOnClickListener { finish() }

        pbDiretores.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                listaDiretores = RetrofitClient.api.getDiretores()
                rgDiretores.removeAllViews()

                listaDiretores.forEachIndexed { index, diretor ->
                    val rb = RadioButton(this@DiretoresActivity).apply {
                        id = View.generateViewId()
                        text = diretor.nome
                        textSize = 16f
                        setTextColor(Color.parseColor("#111827"))
                        setPadding(12, 24, 12, 24)
                        tag = index
                    }
                    rgDiretores.addView(rb)

                    // Marca automaticamente se o usuário já havia escolhido esse diretor antes
                    if (SessaoVotacao.diretorVotado?.id == diretor.id) {
                        rb.isChecked = true
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@DiretoresActivity,
                    "Erro ao carregar diretores: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                pbDiretores.visibility = View.GONE
            }
        }

        btnConfirmar.setOnClickListener {
            if (SessaoVotacao.votoConfirmado) {
                Toast.makeText(this, "Seu voto já foi confirmado e não pode ser alterado.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val selectedId = rgDiretores.checkedRadioButtonId
            if (selectedId == -1) {
                Toast.makeText(this, "Selecione um diretor antes de registrar!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val radioSelecionado = findViewById<RadioButton>(selectedId)
            val indice = radioSelecionado.tag as Int
            val diretorEscolhido = listaDiretores[indice]

            SessaoVotacao.diretorVotado = diretorEscolhido
            Toast.makeText(this, "Voto registrado localmente: ${diretorEscolhido.nome}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}