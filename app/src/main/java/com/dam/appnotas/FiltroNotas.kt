package com.dam.appnotas

import java.text.Normalizer
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val TILDES = "\\p{Mn}+".toRegex()

/** Quita mayúsculas y tildes, para que "examen" encuentre "Exámenes". */
fun simplificar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replace(TILDES, "")
        .lowercase(Locale.ROOT)

/**
 * Las notas que se ven en la lista: las que tienen todas las palabras buscadas y
 * son de la categoría elegida (null = todas). Primero las fijadas y luego las más recientes.
 */
fun filtrar(notas: List<Nota>, busqueda: String, categoria: Categoria?): List<Nota> {
    val palabras = simplificar(busqueda).split(" ").filter { it.isNotBlank() }
    return notas
        .filter { categoria == null || it.categoria == categoria }
        .filter { nota ->
            val contenido = simplificar("${nota.titulo} ${nota.texto}")
            palabras.all { it in contenido }
        }
        .sortedWith(compareByDescending<Nota> { it.fijada }.thenByDescending { it.modificada })
}

/** Días de calendario entre dos momentos: 0 si es el mismo día, 1 si fue ayer. */
fun diasEntre(antes: Long, ahora: Long, zona: TimeZone = TimeZone.getDefault()): Int {
    fun mediodia(momento: Long) = Calendar.getInstance(zona).apply {
        timeInMillis = momento
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    return Math.round((mediodia(ahora) - mediodia(antes)) / 86_400_000.0).toInt()
}
