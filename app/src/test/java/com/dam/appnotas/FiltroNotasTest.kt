package com.dam.appnotas

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class FiltroNotasTest {

    private val examen = Nota(1, "Exámenes", "Repasar JDBC", Categoria.ESTUDIOS, modificada = 100)
    private val compra = Nota(2, "Compra", "Leche y pan", Categoria.PERSONAL, modificada = 300)
    private val idea = Nota(3, "App de recetas", "Con Kotlin", Categoria.IDEAS, modificada = 200)
    private val notas = listOf(examen, compra, idea)

    @Test
    fun sinFiltrosSalenTodasDeLaMasRecienteALaMasAntigua() {
        assertEquals(listOf(compra, idea, examen), filtrar(notas, "", null))
    }

    @Test
    fun lasFijadasVanPrimeroAunqueSeanMasAntiguas() {
        val fijada = examen.copy(fijada = true)
        assertEquals(listOf(fijada, compra, idea), filtrar(listOf(fijada, compra, idea), "", null))
    }

    @Test
    fun buscaSinImportarTildesNiMayusculas() {
        assertEquals(listOf(examen), filtrar(notas, "EXAMENES", null))
        assertEquals(listOf(examen), filtrar(notas, "exámenes", null))
    }

    @Test
    fun buscaEnElTituloYEnElTexto() {
        assertEquals(listOf(examen), filtrar(notas, "examenes jdbc", null))
    }

    @Test
    fun losEspaciosDeMasNoCambianLaBusqueda() {
        assertEquals(listOf(compra), filtrar(notas, "  leche   pan ", null))
    }

    @Test
    fun laBusquedaYLaCategoriaSeCombinan() {
        assertEquals(listOf(idea), filtrar(notas, "", Categoria.IDEAS))
        assertEquals(emptyList<Nota>(), filtrar(notas, "leche", Categoria.IDEAS))
    }

    @Test
    fun ayerEsAyerAunqueHayanPasadoPocosMinutos() {
        val antes = momento(2026, Calendar.DECEMBER, 23, 23, 55)
        val despues = momento(2026, Calendar.DECEMBER, 24, 0, 5)
        assertEquals(1, diasEntre(antes, despues, MADRID))
    }

    @Test
    fun elCambioDeHoraNoDescuadraLosDias() {
        // El 29 de marzo de 2026 tuvo 23 horas en España
        val antes = momento(2026, Calendar.MARCH, 28, 10, 0)
        val despues = momento(2026, Calendar.MARCH, 30, 10, 0)
        assertEquals(2, diasEntre(antes, despues, MADRID))
    }

    private fun momento(ano: Int, mes: Int, dia: Int, hora: Int, minuto: Int): Long =
        Calendar.getInstance(MADRID).apply {
            clear()
            set(ano, mes, dia, hora, minuto)
        }.timeInMillis

    private companion object {
        val MADRID: TimeZone = TimeZone.getTimeZone("Europe/Madrid")
    }
}
