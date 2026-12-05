package com.example.oscarapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import kotlin.jvm.java

class FilmesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filmes)

        val pbFilmes = findViewById<ProgressBar>(R.id.pbFilmes)
        val rvFilmes = findViewById<RecyclerView>(R.id.rvFilmes)
        val btnVoltar = findViewById<MaterialButton>(R.id.btnVoltarFilmes)

        // Define que a lista (RecyclerView) vai rolar na vertical, um item embaixo do outro
        rvFilmes.layoutManager = LinearLayoutManager(this)

        btnVoltar.setOnClickListener { finish() }

        pbFilmes.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                // Busca os filmes na API e já pluga eles no Adapter junto com o que acontece ao clicar num card
                val listaFilmes = RetrofitClient.api.getFilmes()
                rvFilmes.adapter = FilmeAdapter(listaFilmes) { filmeSelecionado ->
                    // Abre a tela de detalhes pendurando os dados do filme clicado na Intent
                    val intent = Intent(this@FilmesActivity, DetalhesFilmeActivity::class.java)
                    intent.putExtra("FILME_ID", filmeSelecionado.id)
                    intent.putExtra("FILME_NOME", filmeSelecionado.nome)
                    intent.putExtra("FILME_GENERO", filmeSelecionado.genero)
                    intent.putExtra("FILME_FOTO", filmeSelecionado.foto)
                    startActivity(intent)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@FilmesActivity,
                    "Erro ao carregar filmes: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                pbFilmes.visibility = View.GONE
            }
        }
    }
}