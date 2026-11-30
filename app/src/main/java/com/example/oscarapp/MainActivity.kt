package com.example.oscarapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {

    // Mude para false assim que o servidor backend estiver rodando!
    private val MODO_TESTE_SEM_SERVIDOR = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etSenha = findViewById<EditText>(R.id.etSenha)
        val btnEntrar = findViewById<MaterialButton>(R.id.btnEntrar)
        val pbLogin = findViewById<ProgressBar>(R.id.pbLogin)

        btnEntrar.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val senha = etSenha.text.toString().trim()

            // Validação obrigatória antes de disparar qualquer requisição
            if (login.isEmpty()) {
                etLogin.error = "Informe o usuário"
                etLogin.requestFocus()
                return@setOnClickListener
            }

            if (senha.isEmpty()) {
                etSenha.error = "Informe a senha"
                etSenha.requestFocus()
                return@setOnClickListener
            }

            if (MODO_TESTE_SEM_SERVIDOR) {
                SessaoVotacao.limpar()
                SessaoVotacao.usuarioId = 1
                SessaoVotacao.tokenServidor = (0..100).random()
                irParaBoasVindas()
                return@setOnClickListener
            }

            pbLogin.visibility = View.VISIBLE
            btnEntrar.isEnabled = false

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.autenticar(LoginRequest(login, senha))
                    if (response.isSuccessful && response.body() != null) {
                        val dados = response.body()!!
                        SessaoVotacao.limpar()
                        SessaoVotacao.usuarioId = dados.usuarioId
                        SessaoVotacao.tokenServidor = dados.token
                        irParaBoasVindas()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Usuário ou senha inválidos!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        "Erro ao conectar com o servidor: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    pbLogin.visibility = View.GONE
                    btnEntrar.isEnabled = true
                }
            }
        }
    }

    private fun irParaBoasVindas() {
        val intent = Intent(this, BoasVindasActivity::class.java)
        startActivity(intent)
        finish()
    }
}