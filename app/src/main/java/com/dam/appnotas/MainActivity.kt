package com.dam.appnotas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var addNotaBoton: Button
    private val adaptador = AdaptadorNotas()

    // Recibe el resultado de AddNotaActivity (título y descripción)
    private val addNotaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val titulo = result.data?.getStringExtra("titulo")
            val descripcion = result.data?.getStringExtra("descripcion")
            if (titulo != null && descripcion != null) {
                adaptador.anadirNota(Notas(titulo, descripcion))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recyclerView = findViewById(R.id.recyclerViewNotas)
        addNotaBoton = findViewById(R.id.addNotaBoton)

        // Sin LayoutManager el RecyclerView no muestra nada
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adaptador

        addNotaBoton.setOnClickListener {
            addNotaLauncher.launch(Intent(this, AddNotaActivity::class.java))
        }
    }
}
