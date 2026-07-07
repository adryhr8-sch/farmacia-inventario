package com.example.farmaciainventario

data class Medicamento(
    val nombre: String,
    val laboratorio: String?,
    val categoría: String?,
    val precio: Int,
    val cantidad: Int,
    val fecha_caducidad: String?,
    val requiere_receta: Boolean,
)
