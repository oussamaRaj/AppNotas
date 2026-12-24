package com.dam.appnotas

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.annotation.VisibleForTesting

/** Guarda las notas en una base de datos SQLite del móvil. */
class BaseNotas(context: Context, nombre: String? = archivo) :
    SQLiteOpenHelper(context, nombre, null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE notas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                texto TEXT NOT NULL,
                categoria TEXT NOT NULL,
                fijada INTEGER NOT NULL,
                modificada INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    // Solo existe la versión 1. Al añadir columnas, el cambio irá aquí.
    override fun onUpgrade(db: SQLiteDatabase, versionAnterior: Int, versionNueva: Int) = Unit

    fun todas(): List<Nota> =
        readableDatabase.query("notas", null, null, null, null, null, null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(leer(cursor))
            }
        }

    fun buscar(id: Long): Nota? =
        readableDatabase.query("notas", null, "id = ?", arrayOf(id.toString()), null, null, null)
            .use { cursor -> if (cursor.moveToFirst()) leer(cursor) else null }

    /** Crea la nota, o la cambia si ya existía. Devuelve su id. */
    fun guardar(nota: Nota): Long {
        val valores = ContentValues().apply {
            if (nota.id != 0L) put("id", nota.id)
            put("titulo", nota.titulo)
            put("texto", nota.texto)
            put("categoria", nota.categoria.name)
            put("fijada", if (nota.fijada) 1 else 0)
            put("modificada", nota.modificada)
        }
        return writableDatabase.insertWithOnConflict(
            "notas", null, valores, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun borrar(id: Long) {
        writableDatabase.delete("notas", "id = ?", arrayOf(id.toString()))
    }

    companion object {
        /** Las pruebas usan otro archivo, para no tocar las notas de verdad. */
        @VisibleForTesting
        var archivo = "notas.db"
    }

    private fun leer(cursor: Cursor) = Nota(
        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
        titulo = cursor.getString(cursor.getColumnIndexOrThrow("titulo")),
        texto = cursor.getString(cursor.getColumnIndexOrThrow("texto")),
        categoria = Categoria.desde(cursor.getString(cursor.getColumnIndexOrThrow("categoria"))),
        fijada = cursor.getInt(cursor.getColumnIndexOrThrow("fijada")) == 1,
        modificada = cursor.getLong(cursor.getColumnIndexOrThrow("modificada"))
    )
}
