package com.finan.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finan.app.viewmodel.FinanViewModel
import java.util.Locale
import kotlin.collections.mapIndexed

private data class ResumenCategoriaGasto(
    val categoria: String,
    val monto: Double,
    val porcentaje: Float,
    val color: Color
)

private val FondoBlanco = Color.White
private val SuperficieClara = Color(0xFFF8FAFC)
private val SuperficieElevada = Color(0xFFF1F5F9)
private val BordeSutil = Color(0xFFE2E8F0)
private val TextoPrincipal = Color(0xFF0F172A)
private val TextoSecundario = Color(0xFF64748B)
private val VerdeIngreso = Color(0xFF15803D)
private val RojoGasto = Color(0xFFBE123C)
private val AcentoIA = Color(0xFF0284C7)

private val PaletaBarras = listOf(
    Color(0xFF0284C7),
    Color(0xFFD97706),
    Color(0xFF7C3AED),
    Color(0xFF059669),
    Color(0xFFE11D48),
    Color(0xFFDB2777),
    Color(0xFF0D9488),
    Color(0xFF2563EB)
)

@Composable
fun HomeScreen(viewModel: FinanViewModel) {
    val ingresos by viewModel.ingresos.collectAsState()
    val gastos by viewModel.gastos.collectAsState()
    val analisisIA by viewModel.analisisIA.collectAsState()
    val cargando by viewModel.cargando.collectAsState()

    val totalIngresos = ingresos.sumOf { it.monto }
    val totalGastos = gastos.sumOf { it.monto }
    val balance = totalIngresos - totalGastos

    val categoriasGasto = remember(gastos, totalGastos) {
        if (totalGastos <= 0.0) {
            emptyList()
        } else {
            val agrupados = gastos
                .groupBy { it.categoria.trim().ifBlank { "Otro" } }
                .entries
                .toList()
            agrupados.mapIndexed { index, entry ->
                val cat = entry.key
                val lista = entry.value
                val sumaCat = lista.sumOf { it.monto }
                val pct = ((sumaCat / totalGastos) * 100.0).toFloat()
                ResumenCategoriaGasto(
                    categoria = cat,
                    monto = sumaCat,
                    porcentaje = pct,
                    color = PaletaBarras[index % PaletaBarras.size]
                )
            }.sortedByDescending { it.monto }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoBlanco)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Barra superior sobre fondo blanco
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "FINAN // PANEL",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AcentoIA,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Resumen Financiero",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            }

            OutlinedButton(
                onClick = { viewModel.cerrarSesion() },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BordeSutil),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextoPrincipal)
            ) {
                Text(
                    text = "Salir",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }

        // Bloque principal de Balance + Ingresos y Gastos apilados
        Surface(
            color = SuperficieClara,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BordeSutil),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "BALANCE DISPONIBLE",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextoSecundario,
                    letterSpacing = 1.sp
                )

                Text(
                    text = String.format(Locale.US, "$%.2f", balance),
                    fontSize = 36.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (balance >= 0.0) TextoPrincipal else RojoGasto
                )

                HorizontalDivider(color = BordeSutil, thickness = 1.dp)

                // Ingresos en fila independiente
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(FondoBlanco)
                        .border(1.dp, VerdeIngreso.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ingresos",
                        color = TextoSecundario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = String.format(Locale.US, "+$%.2f", totalIngresos),
                        color = VerdeIngreso,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                // Gastos en fila independiente
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(FondoBlanco)
                        .border(1.dp, RojoGasto.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gastos",
                        color = TextoSecundario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = String.format(Locale.US, "-$%.2f", totalGastos),
                        color = RojoGasto,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Estadísticas de Gastos por Categoría (Gráfica de barras horizontales)
        Surface(
            color = SuperficieClara,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BordeSutil),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gastos por Categoría",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    Text(
                        text = String.format(Locale.US, "TOTAL $%.2f", totalGastos),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextoSecundario
                    )
                }

                if (categoriasGasto.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(FondoBlanco)
                            .border(1.dp, BordeSutil, RoundedCornerShape(10.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Sin gastos registrados aún para graficar.",
                            fontSize = 13.sp,
                            color = TextoSecundario
                        )
                    }
                } else {
                    categoriasGasto.forEach { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(FondoBlanco)
                                .border(1.dp, BordeSutil, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.categoria,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = TextoPrincipal
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "$%.2f · %.1f%%",
                                        item.monto,
                                        item.porcentaje
                                    ),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = item.color
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SuperficieElevada)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction = (item.porcentaje / 100f).coerceIn(0.02f, 1f))
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(item.color)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Asesor Google IA estilo panel claro con borde acentuado
        Surface(
            color = SuperficieClara,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, AcentoIA.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "GOOGLE IA // ASESOR",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AcentoIA,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Analiza tus movimientos, límites y metas para obtener un diagnóstico rápido.",
                    fontSize = 14.sp,
                    color = TextoSecundario
                )

                Button(
                    onClick = { viewModel.generarConsejosIA() },
                    enabled = !cargando,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcentoIA,
                        contentColor = Color.White,
                        disabledContainerColor = SuperficieElevada,
                        disabledContentColor = TextoSecundario
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (cargando) "Ejecutando análisis..." else "Analizar finanzas con IA",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                if (analisisIA.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(FondoBlanco)
                            .border(1.dp, BordeSutil, RoundedCornerShape(10.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = analisisIA,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = TextoPrincipal
                        )
                    }
                }
            }
        }
    }
}