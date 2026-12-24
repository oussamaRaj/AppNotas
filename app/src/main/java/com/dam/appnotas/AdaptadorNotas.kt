package com.dam.appnotas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class AdaptadorNotas : RecyclerView.Adapter<ViewHolderNota>() {
    private var notas: MutableList<Notas> = mutableListOf()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolderNota {
        val vista: View = LayoutInflater.from(parent.context).inflate(R.layout.fila_nota, parent, false)
        val viewHolder = ViewHolderNota(vista)
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolderNota, position: Int) {
        val nota: Notas = this.notas[position]
        holder.textViewTitulo.text = nota.titulo
        holder.textViewDescripcion.text = nota.descripcion
        holder.menuNota.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_borrar -> {
                    notas.remove(nota)
                    notifyDataSetChanged()
                    true
                }
                else -> {
                    true
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return this.notas.size
    }

    // NUEVO: la lista es privada, así que el adaptador debe ofrecer cómo añadir
    fun anadirNota(nota: Notas) {
        notas.add(nota)
        notifyItemInserted(notas.size - 1)
    }
}
