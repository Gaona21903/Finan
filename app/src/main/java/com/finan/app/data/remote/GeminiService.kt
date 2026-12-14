package com.finan.app.data.remote

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class MovimientoClasificadoIA(
    val tipo: String, // "gasto" o "ingreso"
    val monto: Double,
    val categoria: String,
    val descripcion: String
)

class GeminiService {

    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    suspend fun clasificarMovimiento(texto: String): MovimientoClasificadoIA = withContext(Dispatchers.IO) {
        val categoriasGasto = listOf(
            "Comida",
            "Transporte",
            "Servicios",
            "Ocio",
            "Salud",
            "Educación",
            "Compras",
            "Ahorro",
            "Otro"
        )
        val categoriasIngreso = listOf(
            "Sueldo",
            "Beca",
            "Emprendimiento",
            "Apoyo familiar",
            "Otro"
        )

        val prompt = """
            Analiza el siguiente texto de un movimiento financiero personal y extrae la información en JSON válido (sin markdown ni bloques ```):
            Texto: "$texto"

            Reglas para "tipo":
            - Usa "ingreso" si el usuario recibe, cobra, gana, le pagan o entra dinero (ej: sueldo, quincena, beca, venta, depósito, regalo de dinero).
            - Usa "gasto" si el usuario paga, compra, gasta o sale dinero.

            Reglas para "categoria":
            - Si "tipo" es "ingreso", elige ÚNICAMENTE una de estas: ${categoriasIngreso.joinToString(", ")}.
            - Si "tipo" es "gasto", elige ÚNICAMENTE una de estas: ${categoriasGasto.joinToString(", ")}.

            Responde exactamente con este JSON:
            {"tipo": "gasto", "monto": 0.0, "categoria": "Otro", "descripcion": "resumen breve"}
        """.trimIndent()

        val response = model.generateContent(prompt)
        val rawText = response.text?.trim().orEmpty()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val json = JSONObject(rawText)
        val tipoRaw = json.optString("tipo", "gasto").trim().lowercase()
        val tipo = if (tipoRaw == "ingreso") "ingreso" else "gasto"
        val monto = json.optDouble("monto", 0.0).coerceAtLeast(0.0)

        val listaPermitida = if (tipo == "ingreso") categoriasIngreso else categoriasGasto
        val categoriaRaw = json.optString("categoria", "Otro").trim()
        val categoria = listaPermitida.firstOrNull {
            it.equals(categoriaRaw, ignoreCase = true)
        } ?: "Otro"

        val descripcion = json.optString("descripcion", texto.trim()).ifBlank { texto.trim() }

        MovimientoClasificadoIA(
            tipo = tipo,
            monto = monto,
            categoria = categoria,
            descripcion = descripcion
        )
    }

    suspend fun analizarFinanzas(resumen: String): String = withContext(Dispatchers.IO) {
        val prompt = """
            Eres un asesor de finanzas personales para estudiantes y jóvenes adultos.
            Con base en este resumen, da 3 recomendaciones breves, prácticas y claras en español:
            $resumen
        """.trimIndent()

        val response = model.generateContent(prompt)
        response.text?.trim().orEmpty().ifBlank { "No se pudieron generar consejos en este momento." }
    }
}