package com.finan.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finan.app.viewmodel.FinanViewModel
import java.util.Locale

private val FondoBlancoPlan = Color.White
private val SuperficieClaraPlan = Color(0xFFF8FAFC)
private val SuperficieElevadaPlan = Color(0xFFE2E8F0)
private val BordeSutilPlan = Color(0xFFE2E8F0)
private val TextoPrincipalPlan = Color(0xFF0F172A)
private val TextoSecundarioPlan = Color(0xFF64748B)
private val RojoAlertaPlan = Color(0xFFBE123C)
private val Aviso80Fondo = Color(0xFFFEF3C7)
private val Aviso80Texto = Color(0xFF92400E)
private val Excedido100Fondo = Color(0xFFFFE4E6)
private val AcentoPlan = Color(0xFF0284C7)

@Composable
fun PlaneacionScreen(viewModel: FinanViewModel) {
    var catPresupuesto by remember { mutableStateOf("Comida") }
    var limitePresupuesto by remember { mutableStateOf("") }
    var errorPresupuesto by remember { mutableStateOf<String?>(null) }

    var tituloMeta by remember { mutableStateOf("") }
    var objetivoMeta by remember { mutableStateOf("") }
    var errorMeta by remember { mutableStateOf<String?>(null) }

    val presupuestos by viewModel.presupuestos.collectAsState()
    val metas by viewModel.metas.collectAsState()
    val gastos by viewModel.gastos.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoBlancoPlan)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "FINAN // PLANEACIÓN",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AcentoPlan,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Presupuestos y Metas",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipalPlan
                )
            }
        }

        // Configurar Presupuesto
        item {
            Surface(
                color = SuperficieClaraPlan,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BordeSutilPlan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nuevo Presupuesto Mensual",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipalPlan
                    )
                    OutlinedTextField(
                        value = catPresupuesto,
                        onValueChange = {
                            catPresupuesto = it
                            errorPresupuesto = null
                        },
                        label = { Text("Categoría") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = limitePresupuesto,
                        onValueChange = {
                            limitePresupuesto = it
                            errorPresupuesto = null
                        },
                        label = { Text("Límite mensual ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!errorPresupuesto.isNullOrBlank()) {
                        Text(
                            text = errorPresupuesto.orEmpty(),
                            color = RojoAlertaPlan,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            val lim = limitePresupuesto.toDoubleOrNull()
                            when {
                                catPresupuesto.isBlank() -> {
                                    errorPresupuesto = "Escribe una categoría para el presupuesto."
                                }
                                lim == null || lim <= 0.0 -> {
                                    errorPresupuesto = "Ingresa un límite mensual mayor a $0."
                                }
                                else -> {
                                    errorPresupuesto = null
                                    viewModel.guardarPresupuesto(catPresupuesto.trim(), lim, "2026-12")
                                    limitePresupuesto = ""
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Guardar Presupuesto", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(presupuestos, key = { "pres_${it.id}" }) { pres ->
            val gastadoEnCat = gastos
                .filter { it.categoria.equals(pres.categoria, ignoreCase = true) }
                .sumOf { it.monto }
            val disponible = pres.limiteMensual - gastadoEnCat
            val porcentajeUsado = if (pres.limiteMensual > 0.0) {
                (gastadoEnCat / pres.limiteMensual) * 100.0
            } else {
                0.0
            }
            val progreso = (porcentajeUsado / 100.0).toFloat().coerceIn(0f, 1f)

            val alertaTexto = when {
                porcentajeUsado >= 100.0 -> "Límite excedido (${String.format(Locale.US, "%.1f", porcentajeUsado)}%)"
                porcentajeUsado >= 80.0 -> "Cerca del límite (${String.format(Locale.US, "%.1f", porcentajeUsado)}%)"
                else -> "Dentro del límite (${String.format(Locale.US, "%.1f", porcentajeUsado)}%)"
            }

            val fondoTarjeta = when {
                porcentajeUsado >= 100.0 -> Excedido100Fondo
                porcentajeUsado >= 80.0 -> Aviso80Fondo
                else -> SuperficieClaraPlan
            }

            val colorAlerta = when {
                porcentajeUsado >= 100.0 -> RojoAlertaPlan
                porcentajeUsado >= 80.0 -> Aviso80Texto
                else -> TextoSecundarioPlan
            }

            Surface(
                color = fondoTarjeta,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BordeSutilPlan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${pres.categoria}: $${String.format(Locale.US, "%.2f", gastadoEnCat)} / $${String.format(Locale.US, "%.2f", pres.limiteMensual)}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextoPrincipalPlan,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.eliminarPresupuesto(pres.id) }) {
                            Text("Eliminar", color = RojoAlertaPlan)
                        }
                    }

                    Text(
                        text = "Disponible: $${String.format(Locale.US, "%.2f", disponible)}",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoPrincipalPlan
                    )

                    Text(
                        text = alertaTexto,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = colorAlerta
                    )

                    LinearProgressIndicator(
                        progress = { progreso },
                        color = if (porcentajeUsado >= 100.0) RojoAlertaPlan else AcentoPlan,
                        trackColor = SuperficieElevadaPlan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }
            }
        }

        // Crear Meta de Ahorro
        item {
            Surface(
                color = SuperficieClaraPlan,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BordeSutilPlan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nueva Meta de Ahorro",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipalPlan
                    )
                    OutlinedTextField(
                        value = tituloMeta,
                        onValueChange = {
                            tituloMeta = it
                            errorMeta = null
                        },
                        label = { Text("Nombre de la meta (Ej: Fondo de emergencia)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = objetivoMeta,
                        onValueChange = {
                            objetivoMeta = it
                            errorMeta = null
                        },
                        label = { Text("Monto objetivo ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!errorMeta.isNullOrBlank()) {
                        Text(
                            text = errorMeta.orEmpty(),
                            color = RojoAlertaPlan,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            val obj = objetivoMeta.toDoubleOrNull()
                            when {
                                tituloMeta.isBlank() -> {
                                    errorMeta = "Escribe un nombre para la meta de ahorro."
                                }
                                obj == null || obj <= 0.0 -> {
                                    errorMeta = "Ingresa un monto objetivo mayor a $0."
                                }
                                else -> {
                                    errorMeta = null
                                    viewModel.agregarMeta(tituloMeta.trim(), obj)
                                    tituloMeta = ""
                                    objetivoMeta = ""
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Crear Meta", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(metas, key = { "meta_${it.id}" }) { meta ->
            var montoAbonoTexto by remember(meta.id) { mutableStateOf("") }
            var errorAbono by remember(meta.id) { mutableStateOf<String?>(null) }
            val progreso = if (meta.montoObjetivo > 0) {
                (meta.montoActual / meta.montoObjetivo).toFloat().coerceIn(0f, 1f)
            } else {
                0f
            }

            Surface(
                color = SuperficieClaraPlan,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BordeSutilPlan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = meta.titulo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextoPrincipalPlan,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.eliminarMeta(meta.id) }) {
                            Text("Eliminar", color = RojoAlertaPlan)
                        }
                    }

                    Text(
                        text = "Ahorrado: $${String.format(Locale.US, "%.2f", meta.montoActual)} de $${String.format(Locale.US, "%.2f", meta.montoObjetivo)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = TextoPrincipalPlan
                    )

                    LinearProgressIndicator(
                        progress = { progreso },
                        color = AcentoPlan,
                        trackColor = SuperficieElevadaPlan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = montoAbonoTexto,
                            onValueChange = {
                                montoAbonoTexto = it
                                errorAbono = null
                            },
                            label = { Text("Monto ($)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val montoAbono = montoAbonoTexto.toDoubleOrNull()
                                if (montoAbono == null || montoAbono <= 0.0) {
                                    errorAbono = "Ingresa un monto mayor a $0."
                                } else {
                                    errorAbono = null
                                    viewModel.abonarMeta(
                                        metaId = meta.id,
                                        nuevoMontoActual = meta.montoActual + montoAbono,
                                        tituloMeta = meta.titulo,
                                        montoAbonado = montoAbono
                                    )
                                    montoAbonoTexto = ""
                                }
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Abonar", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (!errorAbono.isNullOrBlank()) {
                        Text(
                            text = errorAbono.orEmpty(),
                            color = RojoAlertaPlan,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}