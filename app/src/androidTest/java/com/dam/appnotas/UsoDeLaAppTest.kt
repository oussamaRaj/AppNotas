package com.dam.appnotas

import android.content.Context
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.action.ViewActions.clearText
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Usa la aplicación como lo haría una persona, con una base de datos solo para pruebas. */
@RunWith(AndroidJUnit4::class)
class UsoDeLaAppTest {

    private val contexto: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var pantalla: ActivityScenario<MainActivity>

    @Before
    fun abrir() {
        BaseNotas.archivo = "pruebas.db"
        contexto.deleteDatabase("pruebas.db")
        pantalla = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun cerrar() {
        pantalla.close()
        contexto.deleteDatabase("pruebas.db")
        BaseNotas.archivo = "notas.db"
    }

    @Test
    fun laNotaGuardadaSaleEnLaListaYSigueAlVolverAAbrir() {
        escribir("Examen", "Repasar JDBC")
        esperarQueAparezca("Examen")

        pantalla.recreate()
        esperarQueAparezca("Repasar JDBC")
    }

    @Test
    fun noDejaGuardarUnaNotaVacia() {
        onView(withId(R.id.botonNueva)).perform(click())
        closeSoftKeyboard()
        onView(withId(R.id.botonGuardar)).perform(click())
        onView(withText(R.string.escribe_algo)).check(matches(isDisplayed()))
    }

    @Test
    fun elBuscadorEncuentraSinTildes() {
        escribir("Exámenes", "Semana del 11")
        escribir("Compra", "Leche y pan")

        onView(withId(R.id.buscador)).perform(replaceText("examenes"))
        esperarQueAparezca("Exámenes")
        esperarQueDesaparezca("Compra")

        onView(withId(R.id.buscador)).perform(clearText())
        esperarQueAparezca("Compra")
    }

    @Test
    fun unaNotaSePuedeCambiar() {
        escribir("Borrador", "Texto")
        esperarQueAparezca("Borrador")
        onView(withText("Borrador")).perform(click())
        onView(withId(R.id.campoTitulo)).perform(replaceText("Versión final"))
        closeSoftKeyboard()
        onView(withId(R.id.botonGuardar)).perform(click())

        esperarQueAparezca("Versión final")
        esperarQueDesaparezca("Borrador")
    }

    @Test
    fun borrarSePuedeDeshacer() {
        escribir("Importante", "No perder")
        esperarQueAparezca("Importante")
        onView(withText("Importante")).perform(click())
        onView(withId(R.id.accionBorrar)).perform(click())
        assertTrue(BaseNotas(contexto).use { it.todas() }.isEmpty())

        onView(withText(R.string.deshacer)).perform(click())
        esperarQueAparezca("Importante")
    }

    @Test
    fun alSalirSinGuardarAvisa() {
        onView(withId(R.id.botonNueva)).perform(click())
        onView(withId(R.id.campoTexto)).perform(replaceText("A medias"))
        closeSoftKeyboard()
        onView(withContentDescription(R.string.volver)).perform(click())
        onView(withText(R.string.salir_titulo)).check(matches(isDisplayed()))

        onView(withText(R.string.descartar)).perform(click())
        onView(withText(R.string.vacio_titulo)).check(matches(isDisplayed()))
    }

    private fun escribir(titulo: String, texto: String) {
        onView(withId(R.id.botonNueva)).perform(click())
        onView(withId(R.id.campoTitulo)).perform(replaceText(titulo))
        onView(withId(R.id.campoTexto)).perform(replaceText(texto))
        closeSoftKeyboard()
        onView(withId(R.id.botonGuardar)).perform(click())
    }

    // La lista se actualiza en segundo plano y con una animación: hay que darle un momento
    private fun esperarQueAparezca(texto: String) = esperar("no ha aparecido: $texto") { seVe(texto) }

    private fun esperarQueDesaparezca(texto: String) = esperar("sigue ahí: $texto") { !seVe(texto) }

    private fun seVe(texto: String): Boolean = try {
        onView(withText(texto)).check(matches(isDisplayed()))
        true
    } catch (_: NoMatchingViewException) {
        false
    } catch (_: AssertionError) {
        false // está en la pantalla, pero todavía no se ve
    }

    private fun esperar(fallo: String, condicion: () -> Boolean) {
        val limite = SystemClock.uptimeMillis() + 10_000
        while (!condicion()) {
            if (SystemClock.uptimeMillis() > limite) throw AssertionError(fallo)
            SystemClock.sleep(100)
        }
    }
}
