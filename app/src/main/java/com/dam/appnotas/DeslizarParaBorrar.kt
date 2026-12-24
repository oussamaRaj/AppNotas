package com.dam.appnotas

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

/** Al deslizar una nota hacia un lado aparece la papelera detrás, y al soltarla se borra. */
class DeslizarParaBorrar(context: Context, private val alBorrar: (Int) -> Unit) :
    ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

    private val densidad = context.resources.displayMetrics.density
    private val esquina = context.resources.getDimension(R.dimen.esquina_tarjeta)
    private val fondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.borrar_fondo)
    }
    private val papelera = ContextCompat.getDrawable(context, R.drawable.ic_borrar)?.mutate()?.apply {
        setTint(ContextCompat.getColor(context, R.color.borrar_tinta))
    }

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ) = false

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        val posicion = viewHolder.bindingAdapterPosition
        if (posicion != RecyclerView.NO_POSITION) alBorrar(posicion)
    }

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        val fila = viewHolder.itemView
        if (abs(dX) > 1f) {
            c.drawRoundRect(
                RectF(
                    fila.left.toFloat(), fila.top.toFloat(),
                    fila.right.toFloat(), fila.bottom.toFloat()
                ),
                esquina, esquina, fondo
            )
            val lado = (24 * densidad).toInt()
            val margen = (24 * densidad).toInt()
            val izquierda = if (dX > 0) fila.left + margen else fila.right - margen - lado
            val arriba = fila.top + (fila.height - lado) / 2
            papelera?.setBounds(izquierda, arriba, izquierda + lado, arriba + lado)
            papelera?.draw(c)
        }
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }
}
