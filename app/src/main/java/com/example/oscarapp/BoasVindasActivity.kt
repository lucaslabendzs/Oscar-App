package com.example.oscarapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class BoasVindasActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_boas_vindas)

        val tvTokenVotacao = findViewById<TextView>(R.id.tvTokenVotacao)
        val btnVotarFilme = findViewById<MaterialButton>(R.id.btnVotarFilme)
        val btnVotarDiretor = findViewById<MaterialButton>(R.id.btnVotarDiretor)
        val btnConfirmarVoto = findViewById<MaterialButton>(R.id.btnConfirmarVoto)
        val btnSair = findViewById<MaterialButton>(R.id.btnSair)


        //pega o valor do token do servidor, converte para string e exibe na tela.
        tvTokenVotacao.text = SessaoVotacao.tokenServidor.toString()

        btnVotarFilme.setOnClickListener {
            startActivity(Intent(this, FilmesActivity::class.java))
        }

        btnVotarDiretor.setOnClickListener {
            startActivity(Intent(this, DiretoresActivity::class.java))
        }

        btnConfirmarVoto.setOnClickListener {
            startActivity(Intent(this, ConfirmarVotoActivity::class.java))
        }

        btnSair.setOnClickListener {
            SessaoVotacao.limpar()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}