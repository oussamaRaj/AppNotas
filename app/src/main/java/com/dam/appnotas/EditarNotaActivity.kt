package com.dam.appnotas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager.LayoutParams
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/** Pantalla para escribir una nota nueva o cambiar una que ya existe. */
class EditarNotaActivity : AppCompatActivity() {

    private lateinit var base: BaseNotas
    private lateinit var barra: MaterialToolbar
    private lateinit var campoTitulo: EditText
    private lateinit var campoTexto: EditText
    private lateinit var botonGuardar: View

    /** La nota tal como estaba al abrir la pantalla, para saber si hay cambios. */
    private lateinit var original: Nota
    private var categoria = Categoria.PERSONAL
    private var fijada = false

    // Solo se activa cuando hay cambios sin guardar
    private val alVolver = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = preguntarAntesDeSalir()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar)

        base = BaseNotas(this)
        original = base.buscar(intent.getLongExtra(ID, 0L)) ?: Nota(
            titulo = "",
            texto = "",
            categoria = Categoria.desde(intent.getStringExtra(CATEGORIA))
        )
        categoria = savedInstanceState?.getString(CATEGORIA)?.let { Categoria.desde(it) }
            ?: original.categoria
        fijada = savedInstanceState?.getBoolean(FIJADA) ?: original.fijada

        barra = findViewById(R.id.barra)
        campoTitulo = findViewById(R.id.campoTitulo)
        campoTexto = findViewById(R.id.campoTexto)
        botonGuardar = findViewById(R.id.botonGuardar)

        // Al girar el móvil, Android repone solo lo que se estaba escribiendo
        if (savedInstanceState == null) {
            campoTitulo.setText(original.titulo)
            campoTexto.setText(original.texto)
        }

        ajustarBarras()
        prepararBarra()
        prepararCategorias()

        campoTitulo.doAfterTextChanged { comprobarCambios() }
        campoTexto.doAfterTextChanged { comprobarCambios() }
        // "Siguiente" en el teclado pasa del título al texto
        campoTitulo.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_NEXT) campoTexto.requestFocus() else false
        }
        botonGuardar.setOnClickListener { guardar() }
        onBackPressedDispatcher.addCallback(this, alVolver)
        comprobarCambios()

        if (esNueva() && savedInstanceState == null) {
            // Nota nueva: se abre con el teclado listo para escribir
            campoTitulo.requestFocus()
            val ajuste = window.attributes.softInputMode and LayoutParams.SOFT_INPUT_MASK_ADJUST
            window.setSoftInputMode(ajuste or LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CATEGORIA, categoria.name)
        outState.putBoolean(FIJADA, fijada)
    }

    override fun onDestroy() {
        base.close()
        super.onDestroy()
    }

    private fun esNueva() = original.id == 0L

    private fun prepararBarra() {
        barra.setTitle(if (esNueva()) R.string.nota_nueva else R.string.editar_nota)
        barra.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        barra.menu.findItem(R.id.accionBorrar).isVisible = !esNueva()
        pintarFijada()
        barra.setOnMenuItemClickListener { opcion ->
            when (opcion.itemId) {
                R.id.accionFijar -> {
                    fijada = !fijada
                    pintarFijada()
                    comprobarCambios()
                }
                R.id.accionCompartir -> compartir()
                R.id.accionBorrar -> borrar()
            }
            true
        }
    }

    private fun pintarFijada() {
        barra.menu.findItem(R.id.accionFijar).apply {
            setIcon(if (fijada) R.drawable.ic_fijada else R.drawable.ic_fijar)
            setTitle(if (fijada) R.string.quitar_fijada else R.string.fijar)
        }
    }

    private fun prepararCategorias() {
        val grupo = findViewById<ChipGroup>(R.id.categoriasNota)
        for (opcion in Categoria.entries) {
            val chip = layoutInflater.inflate(R.layout.chip_categoria, grupo, false) as Chip
            chip.id = View.generateViewId()
            chip.isSaveEnabled = false // la categoría elegida la guardamos nosotros
            chip.setText(opcion.nombre)
            chip.isChecked = opcion == categoria
            chip.setOnClickListener {
                categoria = opcion
                comprobarCambios()
            }
            grupo.addView(chip)
        }
    }

    /** La nota con lo que hay escrito ahora en la pantalla. */
    private fun actual() = original.copy(
        titulo = campoTitulo.text.toString().trim(),
        texto = campoTexto.text.toString().trim(),
        categoria = categoria,
        fijada = fijada
    )

    private fun estaVacia(nota: Nota) = nota.titulo.isEmpty() && nota.texto.isEmpty()

    private fun comprobarCambios() {
        val nota = actual()
        val hayCambios = nota != original
        // Una nota nueva sin escribir no se pierde: se puede salir sin preguntar
        alVolver.isEnabled = hayCambios && !(esNueva() && estaVacia(nota))
    }

    private fun guardar() {
        val nota = actual()
        if (estaVacia(nota)) {
            avisar(R.string.escribe_algo)
            campoTitulo.requestFocus()
            return
        }
        if (nota != original) {
            base.guardar(nota.copy(modificada = System.currentTimeMillis()))
            setResult(RESULT_OK)
        }
        finish()
    }

    /** La borra la pantalla principal, porque allí se puede deshacer. */
    private fun borrar() {
        setResult(RESULT_OK, Intent().putExtra(BORRAR, original.id))
        finish()
    }

    private fun compartir() {
        val nota = actual()
        if (estaVacia(nota)) {
            avisar(R.string.escribe_algo)
            return
        }
        val contenido = listOf(nota.titulo, nota.texto).filter { it.isNotEmpty() }
        val envio = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, nota.titulo)
            .putExtra(Intent.EXTRA_TEXT, contenido.joinToString("\n\n"))
        startActivity(Intent.createChooser(envio, getString(R.string.compartir)))
    }

    private fun preguntarAntesDeSalir() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.salir_titulo)
            .setMessage(R.string.salir_texto)
            .setPositiveButton(R.string.guardar) { _, _ -> guardar() }
            .setNegativeButton(R.string.descartar) { _, _ -> finish() }
            .setNeutralButton(R.string.seguir) { _, _ -> }
            .show()
    }

    private fun avisar(mensaje: Int) {
        Snackbar.make(botonGuardar, mensaje, Snackbar.LENGTH_SHORT)
            .setAnchorView(botonGuardar)
            .show()
    }

    /** Deja sitio para las barras del sistema y para el teclado. */
    private fun ajustarBarras() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            vista.updatePadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }
    }

    companion object {
        const val ID = "id"
        const val CATEGORIA = "categoria"
        const val BORRAR = "borrar"
        private const val FIJADA = "fijada"
    }
}
