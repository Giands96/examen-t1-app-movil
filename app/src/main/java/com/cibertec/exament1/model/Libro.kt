package com.cibertec.exament1.model

data class Libro(
    val titulo: String,
    val precio: Double,
    val cantidad: Int,
    val categorias: String
){
   val subtotal: Double
       get() = precio * cantidad
}