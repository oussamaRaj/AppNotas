package com.dam.appnotas

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.clearText
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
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
        onView(withText("Examen")).check(matches(isDisplayed()))

        pantalla.recreate()
        onView(withText("Repasar JDBC")).check(matches(isDisplayed()))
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
        onView(withText("Exámenes")).check(matches(isDisplayed()))
        onView(withText("Compra")).check(doesNotExist())

        onView(withId(R.id.buscador)).perform(clearText())
        onView(withText("Compra")).check(matches(isDisplayed()))
    }

    @Test
    fun unaNotaSePuedeCambiar() {
        escribir("Borrador", "Texto")
        onView(withText("Borrador")).perform(click())
        onView(withId(R.id.campoTitulo)).perform(replaceText("Versión final"))
        closeSoftKeyboard()
        onView(withId(R.id.botonGuardar)).perform(click())

        onView(withText("Versión final")).check(matches(isDisplayed()))
        onView(withText("Borrador")).check(doesNotExist())
    }

    @Test
    fun borrarSePuedeDeshacer() {
        escribir("Importante", "No perder")
        onView(withText("Importante")).perform(click())
        onView(withId(R.id.accionBorrar)).perform(click())
        onView(withText("Importante")).check(doesNotExist())

        onView(withText(R.string.deshacer)).perform(click())
        onView(withText("Importante")).check(matches(isDisplayed()))
    }

    @Test
    fun alSalirSinGuardarAvisa() {
        onView(withId(R.id.botonNueva)).perform(click())
        onView(withId(R.id.campoTexto)).perform(replaceText("A medias"))
        closeSoftKeyboard()
        pressBack()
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
}
