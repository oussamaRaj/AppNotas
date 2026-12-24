package com.dam.appnotas

/** Una nota. El id vale 0 mientras no está guardada en la base de datos. */
data class Nota(
    val id: Long = 0,
    val titulo: String,
    val texto: String,
    val categoria: Categoria = Categoria.PERSONAL,
    val fijada: Boolean = false,
    val modificada: Long = 0
)
