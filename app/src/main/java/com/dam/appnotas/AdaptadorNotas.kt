package com.dam.appnotas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter

/** Pinta las notas en la lista. ListAdapter calcula qué ha cambiado y solo anima eso. */
class AdaptadorNotas(private val alPulsar: (Nota) -> Unit) :
    ListAdapter<Nota, ViewHolderNota>(Diferencias) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderNota {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.fila_nota, parent, false)
        return ViewHolderNota(vista)
    }

    override fun onBindViewHolder(holder: ViewHolderNota, position: Int) {
        val nota = getItem(position)
        holder.mostrar(nota)
        holder.itemView.setOnClickListener { alPulsar(nota) }
    }

    fun notaEn(posicion: Int): Nota = getItem(posicion)

    private object Diferencias : DiffUtil.ItemCallback<Nota>() {
        override fun areItemsTheSame(oldItem: Nota, newItem: Nota) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Nota, newItem: Nota) = oldItem == newItem
    }
}
