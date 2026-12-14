package com.finan.app.data.models

data class Gasto(
    val id: String = "",
    val userId: String = "",
    val monto: Double = 0.0,
    val categoria: String = "", // Ej: Comida, Transporte, Servicios, Ocio, Salud
    val descripcion: String = "",
    val fecha: Long = System.currentTimeMillis()
)