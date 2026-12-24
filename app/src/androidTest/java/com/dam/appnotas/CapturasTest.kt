package com.dam.appnotas

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.appcompat.app.AppCompatDelegate
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Hace las capturas del README con notas de ejemplo. Quedan en
 * app/build/outputs/connected_android_test_additional_output.
 */
@RunWith(AndroidJUnit4::class)
class CapturasTest {

    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto: Context = instrumentacion.targetContext

    @Before
    fun crearNotas() {
        BaseNotas.archivo = "capturas.db"
        contexto.deleteDatabase("capturas.db")
        BaseNotas(contexto).use { base ->
            base.guardar(
                nota("Examen de Acceso a Datos", "Repasar JDBC, transacciones y el patrón DAO.",
                    Categoria.ESTUDIOS, dias = 3, fijada = true)
            )
            base.guardar(
                nota("Compra", "Leche, huevos, tomates, café y pan.", Categoria.PERSONAL, dias = 1)
            )
            base.guardar(
                nota("App para repartir gastos",
                    "Cada uno apunta lo que paga y la aplicación calcula quién debe a quién.",
                    Categoria.IDEAS, dias = 2)
            )
            base.guardar(
                nota("Preguntas para la entrevista",
                    "Cómo es el equipo, con qué tecnologías trabajan y cómo se reparten las tareas.",
                    Categoria.TRABAJO, dias = 5)
            )
            base.guardar(
                nota("Entrega de Android", "Subir el proyecto y grabar el vídeo.",
                    Categoria.ESTUDIOS, dias = 8)
            )
        }
    }

    @After
    fun limpiar() {
        contexto.deleteDatabase("capturas.db")
        BaseNotas.archivo = "notas.db"
        ponerModo(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    @Test
    fun claro() = capturar("claro", AppCompatDelegate.MODE_NIGHT_NO)

    @Test
    fun oscuro() = capturar("oscuro", AppCompatDelegate.MODE_NIGHT_YES)

    private fun capturar(nombre: String, modo: Int) {
        ponerModo(modo)
        ActivityScenario.launch(MainActivity::class.java).use {
            guardarImagen("lista-$nombre")
            onView(withText("App para repartir gastos")).perform(click())
            guardarImagen("editar-$nombre")
        }
    }

    private fun ponerModo(modo: Int) =
        instrumentacion.runOnMainSync { AppCompatDelegate.setDefaultNightMode(modo) }

    private fun nota(
        titulo: String, texto: String, categoria: Categoria, dias: Long, fijada: Boolean = false
    ) = Nota(
        titulo = titulo, texto = texto, categoria = categoria, fijada = fijada,
        modificada = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(dias)
    )

    private fun guardarImagen(nombre: String) {
        instrumentacion.waitForIdleSync()
        SystemClock.sleep(4_000) // el emulador puede tardar en terminar de dibujar
        val carpeta = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")
            ?.let { File(it) } ?: contexto.getExternalFilesDir(null)!!
        File(carpeta, "$nombre.png").outputStream().use { salida ->
            instrumentacion.uiAutomation.takeScreenshot()
                .compress(Bitmap.CompressFormat.PNG, 100, salida)
        }
    }
}
