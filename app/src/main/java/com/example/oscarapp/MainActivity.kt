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

    // Chave liga/desliga pra conseguir testar o app mesmo quando o backend estiver desligado
    private val MODO_TESTE_SEM_SERVIDOR = false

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

            // Se o modo teste estiver ligado, inventa um ID e um token aleatório e entra direto sem chamar a API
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
                        // Pega os dados do servidor
                        val dados = response.body()!!
                        SessaoVotacao.limpar()
                        SessaoVotacao.usuarioId = dados.usuarioId
                        SessaoVotacao.tokenServidor = dados.token
                        irParaBoasVindas()
                    } else {

                        response.mensagemDeErro("Usuário ou senha inválidos!")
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

    // Abre a tela de boas-vindas e mata a tela de login pro botão "Voltar" do celular não voltar pra cá
    private fun irParaBoasVindas() {
        val intent = Intent(this, BoasVindasActivity::class.java)
        startActivity(intent)
        finish()
    }
}