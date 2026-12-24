package com.dam.appnotas

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar

/** Pantalla principal: la lista de notas, con el buscador y las categorías. */
class MainActivity : AppCompatActivity() {

    private lateinit var base: BaseNotas
    private lateinit var lista: RecyclerView
    private lateinit var buscador: EditText
    private lateinit var contador: TextView
    private lateinit var categorias: ChipGroup
    private lateinit var botonNueva: ExtendedFloatingActionButton
    private lateinit var vacio: View
    private lateinit var vacioTitulo: TextView
    private lateinit var vacioTexto: TextView
    private lateinit var vacioBoton: MaterialButton

    private val adaptador = AdaptadorNotas { abrir(it.id) }
    private var notas: List<Nota> = emptyList()
    private var categoria: Categoria? = null
    private var subirAlPintar = false

    // Vuelve de la pantalla de editar. Si allí se pulsó Borrar, trae el id de la nota.
    private val editar = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        val borrada = resultado.data?.getLongExtra(EditarNotaActivity.BORRAR, 0L) ?: 0L
        if (borrada != 0L) base.buscar(borrada)?.let { borrar(it) }
        else if (resultado.resultCode == RESULT_OK) subirAlPintar = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La cabecera es verde, así que la hora y la batería van siempre en blanco
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_main)

        base = BaseNotas(this)
        categoria = savedInstanceState?.getString(CATEGORIA)?.let { Categoria.desde(it) }

        lista = findViewById(R.id.lista)
        buscador = findViewById(R.id.buscador)
        contador = findViewById(R.id.contador)
        categorias = findViewById(R.id.categorias)
        botonNueva = findViewById(R.id.botonNueva)
        vacio = findViewById(R.id.vacio)
        vacioTitulo = findViewById(R.id.vacioTitulo)
        vacioTexto = findViewById(R.id.vacioTexto)
        vacioBoton = findViewById(R.id.vacioBoton)

        ajustarBarras()
        prepararLista()
        prepararCategorias()

        val limpiar = findViewById<View>(R.id.limpiar)
        buscador.doAfterTextChanged {
            limpiar.isVisible = !it.isNullOrEmpty()
            pintar()
        }
        limpiar.setOnClickListener { buscador.text.clear() }
        botonNueva.setOnClickListener { abrir(0L) }
        vacioBoton.setOnClickListener { quitarFiltros() }
    }

    override fun onResume() {
        super.onResume()
        cargar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CATEGORIA, categoria?.name)
    }

    override fun onDestroy() {
        base.close()
        super.onDestroy()
    }

    private fun prepararLista() {
        // Una columna en el móvil y dos en pantallas anchas
        lista.layoutManager = StaggeredGridLayoutManager(
            resources.getInteger(R.integer.columnas), StaggeredGridLayoutManager.VERTICAL
        )
        lista.adapter = adaptador
        ItemTouchHelper(DeslizarParaBorrar(this) { posicion ->
            borrar(adaptador.notaEn(posicion))
        }).attachToRecyclerView(lista)

        // Al bajar por la lista el botón se encoge para no tapar las notas
        lista.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) botonNueva.shrink() else if (dy < 0) botonNueva.extend()
            }
        })
    }

    private fun prepararCategorias() {
        // null es "Todas"
        for (opcion in listOf<Categoria?>(null) + Categoria.entries) {
            val chip = layoutInflater.inflate(R.layout.chip_categoria, categorias, false) as Chip
            chip.id = View.generateViewId()
            chip.isSaveEnabled = false // la categoría elegida la guardamos nosotros
            chip.setText(opcion?.nombre ?: R.string.categoria_todas)
            chip.isChecked = opcion == categoria
            chip.setOnClickListener {
                categoria = opcion
                pintar()
                lista.scrollToPosition(0)
            }
            categorias.addView(chip)
        }
    }

    private fun cargar() {
        notas = base.todas()
        pintar()
    }

    private fun pintar() {
        val visibles = filtrar(notas, buscador.text.toString(), categoria)
        adaptador.submitList(visibles) {
            // La nota recién guardada queda la primera: hay que subir para verla
            if (subirAlPintar) lista.scrollToPosition(0)
            subirAlPintar = false
        }
        contador.text = if (notas.isEmpty()) {
            getString(R.string.sin_notas)
        } else {
            resources.getQuantityString(R.plurals.total_notas, notas.size, notas.size)
        }

        vacio.isVisible = visibles.isEmpty()
        if (visibles.isEmpty()) {
            val hayNotas = notas.isNotEmpty()
            vacioTitulo.setText(if (hayNotas) R.string.nada_titulo else R.string.vacio_titulo)
            vacioTexto.setText(if (hayNotas) R.string.nada_texto else R.string.vacio_texto)
            vacioBoton.isVisible = hayNotas
            botonNueva.extend()
        }
    }

    private fun quitarFiltros() {
        categoria = null
        categorias.check(categorias.getChildAt(0).id)
        buscador.text.clear()
        pintar()
    }

    private fun abrir(id: Long) {
        editar.launch(
            Intent(this, EditarNotaActivity::class.java)
                .putExtra(EditarNotaActivity.ID, id)
                .putExtra(EditarNotaActivity.CATEGORIA, categoria?.name)
        )
    }

    private fun borrar(nota: Nota) {
        base.borrar(nota.id)
        cargar()
        Snackbar.make(botonNueva, R.string.nota_borrada, TIEMPO_DESHACER)
            .setAnchorView(botonNueva)
            .setAction(R.string.deshacer) {
                base.guardar(nota)
                cargar()
            }
            .show()
    }

    /** Deja sitio para las barras del sistema y para el teclado. */
    private fun ajustarBarras() {
        val cabecera = findViewById<View>(R.id.cabecera)
        val arriba = cabecera.paddingTop
        val abajoLista = lista.paddingBottom
        val margenBoton = resources.getDimensionPixelSize(R.dimen.margen_pantalla)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            vista.updatePadding(left = barras.left, right = barras.right)
            cabecera.updatePadding(top = arriba + barras.top)
            lista.updatePadding(bottom = abajoLista + barras.bottom)
            botonNueva.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = margenBoton + barras.bottom
            }
            insets
        }
    }

    private companion object {
        const val CATEGORIA = "categoria"
        const val TIEMPO_DESHACER = 7_000 // milisegundos
    }
}
