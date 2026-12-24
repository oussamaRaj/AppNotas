package com.dam.appnotas

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba la base de datos en un móvil o emulador, con una base que solo vive en memoria. */
@RunWith(AndroidJUnit4::class)
class BaseNotasTest {

    private lateinit var base: BaseNotas
    private val nota = Nota(
        titulo = "Examen", texto = "Tema 4", categoria = Categoria.ESTUDIOS,
        fijada = true, modificada = 1234
    )

    @Before
    fun abrir() {
        base = BaseNotas(InstrumentationRegistry.getInstrumentation().targetContext, nombre = null)
    }

    @After
    fun cerrar() = base.close()

    @Test
    fun guardaTodosLosDatosDeLaNota() {
        val id = base.guardar(nota)
        assertEquals(nota.copy(id = id), base.buscar(id))
    }

    @Test
    fun guardarOtraVezCambiaLaNotaSinRepetirla() {
        val id = base.guardar(nota)
        base.guardar(nota.copy(id = id, titulo = "Examen final"))
        assertEquals(listOf("Examen final"), base.todas().map { it.titulo })
    }

    @Test
    fun unaNotaBorradaSePuedeRecuperar() {
        val id = base.guardar(nota)
        base.borrar(id)
        assertNull(base.buscar(id))

        base.guardar(nota.copy(id = id))
        assertEquals(nota.copy(id = id), base.buscar(id))
    }
}
