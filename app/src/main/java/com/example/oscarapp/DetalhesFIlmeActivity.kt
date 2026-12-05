package com.example.oscarapp

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.squareup.picasso.Picasso

class DetalhesFilmeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_filme)

        val ivPoster = findViewById<ImageView>(R.id.ivPosterDetalhe)
        val tvNome = findViewById<TextView>(R.id.tvNomeFilmeDetalhe)
        val tvGenero = findViewById<TextView>(R.id.tvGeneroFilmeDetalhe)
        val btnVotar = findViewById<MaterialButton>(R.id.btnVotarEsteFilme)
        val btnVoltar = findViewById<MaterialButton>(R.id.btnVoltarDetalhe)

        val id = intent.getStringExtra("FILME_ID") ?: ""
        val nome = intent.getStringExtra("FILME_NOME") ?: ""
        val genero = intent.getStringExtra("FILME_GENERO") ?: ""
        val foto = intent.getStringExtra("FILME_FOTO") ?: ""

        tvNome.text = nome
        tvGenero.text = "Gênero: $genero"
        // Se veio o link da foto do pôster, usa a biblioteca Picasso pra baixar da internet e mostrar na tela
        if (foto.isNotBlank()) {
            Picasso.get()
                .load(foto)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .into(ivPoster)
        }

        btnVotar.setOnClickListener {
            if (SessaoVotacao.votoConfirmado) {
                Toast.makeText(this, "Seu voto já foi confirmado e não pode ser alterado.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            SessaoVotacao.filmeVotado = Filme(id, nome, genero, foto)
            Toast.makeText(this, "Voto registrado localmente: $nome", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnVoltar.setOnClickListener { finish() }
    }
}