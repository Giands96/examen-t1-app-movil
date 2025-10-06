package com.cibertec.exament1.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.cibertec.exament1.model.Libro

class LibroViewModel : ViewModel() {

    val listaLibros = mutableStateListOf<Libro>()
    //Valores
    val subtotal = mutableStateOf(0.0)
    val descuento = mutableStateOf(0.0)
    val total = mutableStateOf(0.0)
    val porcentaje = mutableStateOf(0.0)


    val mostrarResumen = mutableStateOf(false)

    //Añadir Libro

    fun agregarLibro(libro: Libro) {
        listaLibros.add(libro)
        recalcularTotales()
    }

    fun eliminarLibro(libro: Libro){
        listaLibros.remove(libro)
        recalcularTotales()
    }

    fun limpiarCarrito(){
        listaLibros.clear()
        subtotal.value = 0.0
        descuento.value = 0.0
        total.value = 0.0
        porcentaje.value = 0.0
        mostrarResumen.value = false
    }

    private fun calcularPorcentaje(totalLibros: Int): Double {
        return when (totalLibros){
            in 1..2 -> 0.0
            in 3.. 5 -> 0.10
            in 6..10 -> 0.15
            else -> 0.20
        }
    }

    fun recalcularTotales() {
        //Subtotal bruto
        subtotal.value = listaLibros.sumOf {it.subtotal}
        val totalLibros = listaLibros.sumOf {it.cantidad}

        val porcentajeDescuento = calcularPorcentaje(totalLibros)
        porcentaje.value = porcentajeDescuento

        descuento.value = subtotal.value * porcentajeDescuento
        total.value = subtotal.value - descuento.value

        //Si hay libros, no mostrar el resumen
        if (listaLibros.isNotEmpty()){
            mostrarResumen.value = false
        }



    }



}