package com.dam.appnotas

import androidx.annotation.ColorRes
import androidx.annotation.StringRes

/** Las categorías de una nota, con su nombre y sus colores. */
enum class Categoria(
    @param:StringRes val nombre: Int,
    @param:ColorRes val fondo: Int,
    @param:ColorRes val tinta: Int
) {
    PERSONAL(R.string.categoria_personal, R.color.personal_fondo, R.color.personal_tinta),
    ESTUDIOS(R.string.categoria_estudios, R.color.estudios_fondo, R.color.estudios_tinta),
    TRABAJO(R.string.categoria_trabajo, R.color.trabajo_fondo, R.color.trabajo_tinta),
    IDEAS(R.string.categoria_ideas, R.color.ideas_fondo, R.color.ideas_tinta);

    companion object {
        /** Si el nombre guardado no existe, usa PERSONAL en lugar de fallar. */
        fun desde(nombre: String?): Categoria = entries.find { it.name == nombre } ?: PERSONAL
    }
}
