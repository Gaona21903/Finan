package com.finan.app.data.models

data class Presupuesto(
    val id: String = "",
    val userId: String = "",
    val categoria: String = "",
    val limiteMensual: Double = 0.0,
    val mesAnio: String = "" // Ej: "2026-12"
)