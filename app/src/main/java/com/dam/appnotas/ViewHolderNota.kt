package com.dam.appnotas

import android.content.res.ColorStateList
import android.text.format.DateFormat
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ViewHolderNota(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val titulo: TextView = itemView.findViewById(R.id.filaTitulo)
    private val texto: TextView = itemView.findViewById(R.id.filaTexto)
    private val categoria: TextView = itemView.findViewById(R.id.filaCategoria)
    private val fecha: TextView = itemView.findViewById(R.id.filaFecha)
    private val fijada: ImageView = itemView.findViewById(R.id.filaFijada)

    fun mostrar(nota: Nota) {
        val contexto = itemView.context

        titulo.text = nota.titulo
        titulo.isVisible = nota.titulo.isNotBlank()
        texto.text = nota.texto
        texto.isVisible = nota.texto.isNotBlank()

        categoria.setText(nota.categoria.nombre)
        categoria.setTextColor(ContextCompat.getColor(contexto, nota.categoria.tinta))
        categoria.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(contexto, nota.categoria.fondo))

        fecha.text = fechaCorta(nota.modificada)
        fijada.isVisible = nota.fijada
    }

    /** "Hoy, 17:30", "Ayer" o "12 dic". */
    private fun fechaCorta(momento: Long): String {
        val contexto = itemView.context
        return when (diasEntre(momento, System.currentTimeMillis())) {
            0 -> contexto.getString(
                R.string.fecha_hoy, DateFormat.getTimeFormat(contexto).format(Date(momento))
            )
            1 -> contexto.getString(R.string.fecha_ayer)
            else -> SimpleDateFormat("d MMM", ESPANOL).format(Date(momento))
        }
    }

    private companion object {
        // La aplicación solo está en español, así que los meses también
        val ESPANOL: Locale = Locale.forLanguageTag("es-ES")
    }
}
