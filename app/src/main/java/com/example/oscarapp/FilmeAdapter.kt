package com.example.oscarapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

// Adaptador que pega a lista de filmes e desenha cada linha na tela
class FilmeAdapter(
    private val filmes: List<Filme>,
    private val onItemClick: (Filme) -> Unit // Função de clique que vem lá da Activity
) : RecyclerView.Adapter<FilmeAdapter.FilmeViewHolder>() {

    // Guarda as referências dos componentes de UM card/item da lista pra não ficar buscando toda hora
    class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPoster: ImageView = itemView.findViewById(R.id.ivPosterItem)
        val tvNome: TextView = itemView.findViewById(R.id.tvNomeFilmeItem)
        val tvGenero: TextView = itemView.findViewById(R.id.tvGeneroFilmeItem)
    }

    // Cria o molde visual, quando precisa desenhar um item novo na tela
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    // Preenche os dados do filme daquela posição específica dentro do molde visual
    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        val filme = filmes[position]
        holder.tvNome.text = filme.nome
        holder.tvGenero.text = filme.genero

        if (filme.foto.isNotBlank()) {
            Picasso.get()
                .load(filme.foto)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .into(holder.ivPoster)
        } else {
            // Se o filme vier sem link de foto, coloca um ícone padrão pro card não ficar vazio
            holder.ivPoster.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        // Quando clicar no card inteiro, avisa a Activity passando qual filme foi tocado
        holder.itemView.setOnClickListener {
            onItemClick(filme)
        }
    }

    // Fala pro RecyclerView quantos itens existem no total pra ele saber onde a lista acaba
    override fun getItemCount(): Int = filmes.size
}