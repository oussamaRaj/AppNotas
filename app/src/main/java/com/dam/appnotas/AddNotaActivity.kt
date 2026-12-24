package com.dam.appnotas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddNotaActivity : AppCompatActivity() {

    private lateinit var etTitulo: EditText
    private lateinit var etDesc: EditText
    private lateinit var buttonAdd: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.add_notas)
        // Guardamos el padding original (16dp) y le sumamos el de las barras del sistema
        val raiz = findViewById<android.view.View>(R.id.main)
        val pl = raiz.paddingLeft
        val pt = raiz.paddingTop
        val pr = raiz.paddingRight
        val pb = raiz.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                pl + systemBars.left,
                pt + systemBars.top,
                pr + systemBars.right,
                pb + systemBars.bottom
            )
            insets
        }

        etTitulo = findViewById(R.id.editTextTituloNota)
        etDesc = findViewById(R.id.editTextDescripcionNota)
        buttonAdd = findViewById(R.id.buttonAddNota)

        buttonAdd.setOnClickListener {
            if (etTitulo.text.isNotBlank() && etDesc.text.isNotBlank()) {
                val resultIntent = Intent()
                resultIntent.putExtra("titulo", etTitulo.text.toString())
                resultIntent.putExtra("descripcion", etDesc.text.toString())
                setResult(RESULT_OK, resultIntent)
                finish()
            } else {
                Toast.makeText(this, "texto vacío", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
