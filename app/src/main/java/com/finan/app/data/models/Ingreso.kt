package com.finan.app.data.models

data class Ingreso(
    val id: String = "",
    val userId: String = "",
    val monto: Double = 0.0,
    val categoria: String = "", // Ej: Sueldo, Freelance, Venta, Otro
    val descripcion: String = "",
    val fecha: Long = System.currentTimeMillis()
)