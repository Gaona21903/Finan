package com.finan.app.data.models

data class MetaAhorro(
    val id: String = "",
    val userId: String = "",
    val titulo: String = "",
    val montoObjetivo: Double = 0.0,
    val montoActual: Double = 0.0,
    val fechaLimite: Long = 0L
)