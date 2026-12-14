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
import com.finan.app.data.models.Gasto
import com.finan.app.data.models.Ingreso
import com.finan.app.viewmodel.FinanViewModel
import java.util.Locale

private val FondoBlancoMov = Color.White
private val SuperficieClaraMov = Color(0xFFF8FAFC)
private val SuperficieSuaveMov = Color(0xFFF1F5F9)
private val BordeSutilMov = Color(0xFFE2E8F0)
private val TextoPrincipalMov = Color(0xFF0F172A)
private val TextoSecundarioMov = Color(0xFF64748B)
private val VerdeIngresoMov = Color(0xFF15803D)
private val VerdeFondoMov = Color(0xFFDCFCE7)
private val RojoGastoMov = Color(0xFFBE123C)
private val RojoFondoMov = Color(0xFFFFE4E6)
private val AcentoIAMov = Color(0xFF0284C7)

private sealed interface MovimientoEditable {
    data class IngresoItem(val ingreso: Ingreso) : MovimientoEditable
    data class GastoItem(val gasto: Gasto) : MovimientoEditable
}

@Composable
fun MovimientosScreen(viewModel: FinanViewModel) {
    val ingresos by viewModel.ingresos.collectAsState()
    val gastos by viewModel.gastos.collectAsState()
    val cargando by viewModel.cargando.collectAsState()

    val totalIngresos = ingresos.sumOf { it.monto }
    val totalGastos = gastos.sumOf { it.monto }

    var textoIA by remember { mutableStateOf("") }
    var errorIA by remember { mutableStateOf<String?>(null) }

    var esIngreso by remember { mutableStateOf(false) }
    var montoTexto by remember { mutableStateOf("") }
    var categoriaTexto by remember { mutableStateOf("") }
    var descripcionTexto by remember { mutableStateOf("") }
    var errorManual by remember { mutableStateOf<String?>(null) }

    var editando by remember { mutableStateOf<MovimientoEditable?>(null) }
    var editMontoTexto by remember { mutableStateOf("") }
    var editCategoriaTexto by remember { mutableStateOf("") }
    var editDescripcionTexto by remember { mutableStateOf("") }
    var errorEdicion by remember { mutableStateOf<String?>(null) }

    fun abrirEditorIngreso(item: Ingreso) {
        editando = MovimientoEditable.IngresoItem(item)
        editMontoTexto = item.monto.toString()
        editCategoriaTexto = item.categoria
        editDescripcionTexto = item.descripcion
        errorEdicion = null
    }

    fun abrirEditorGasto(item: Gasto) {
        editando = MovimientoEditable.GastoItem(item)
        editMontoTexto = item.monto.toString()
        editCategoriaTexto = item.categoria
        editDescripcionTexto = item.descripcion
        errorEdicion = null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoBlancoMov)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado + mini resumen de totales
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "FINAN // BITÁCORA",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AcentoIAMov,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Movimientos",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextoPrincipalMov
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = VerdeFondoMov.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VerdeIngresoMov.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "ENTRADAS",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = VerdeIngresoMov
                            )
                            Text(
                                text = String.format(Locale.US, "+$%.2f", totalIngresos),
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = VerdeIngresoMov
                            )
                        }
                    }

                    Surface(
                        color = RojoFondoMov.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RojoGastoMov.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "SALIDAS",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = RojoGastoMov
                            )
                            Text(
                                text = String.format(Locale.US, "-$%.2f", totalGastos),
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = RojoGastoMov
                            )
                        }
                    }
                }
            }
        }

        // Registro rápido con Google IA
        item {
            Surface(
                color = SuperficieClaraMov,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AcentoIAMov.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "GOOGLE IA // ASISTENTE DE REGISTRO",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AcentoIAMov,
                        letterSpacing = 1.sp
                    )
                    OutlinedTextField(
                        value = textoIA,
                        onValueChange = {
                            textoIA = it
                            errorIA = null
                        },
                        label = { Text("Ej: Gasté 180 en comida o Cobré 2500 de quincena") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!errorIA.isNullOrBlank()) {
                        Text(
                            text = errorIA.orEmpty(),
                            color = RojoGastoMov,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            if (textoIA.isBlank()) {
                                errorIA = "Escribe una frase para que la IA clasifique el movimiento."
                            } else {
                                errorIA = null
                                viewModel.registrarGastoConIA(textoIA.trim())
                                textoIA = ""
                            }
                        },
                        enabled = !cargando,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcentoIAMov,
                            contentColor = Color.White,
                            disabledContainerColor = SuperficieSuaveMov,
                            disabledContentColor = TextoSecundarioMov
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text(
                            text = if (cargando) "Analizando..." else "Registrar con Google IA",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Registro manual
        item {
            Surface(
                color = SuperficieClaraMov,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BordeSutilMov),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nuevo Movimiento Manual",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipalMov
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !esIngreso,
                            onClick = { esIngreso = false },
                            label = { Text("Gasto") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = esIngreso,
                            onClick = { esIngreso = true },
                            label = { Text("Ingreso") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = montoTexto,
                        onValueChange = {
                            montoTexto = it
                            errorManual = null
                        },
                        label = { Text("Monto ($)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = categoriaTexto,
                        onValueChange = {
                            categoriaTexto = it
                            errorManual = null
                        },
                        label = { Text("Categoría (Ej: Comida, Transporte, Salario)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = descripcionTexto,
                        onValueChange = {
                            descripcionTexto = it
                            errorManual = null
                        },
                        label = { Text("Descripción") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!errorManual.isNullOrBlank()) {
                        Text(
                            text = errorManual.orEmpty(),
                            color = RojoGastoMov,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            val monto = montoTexto.toDoubleOrNull()
                            when {
                                monto == null || monto <= 0.0 -> {
                                    errorManual = "Ingresa un monto válido mayor a $0."
                                }
                                categoriaTexto.isBlank() -> {
                                    errorManual = "Escribe una categoría."
                                }
                                descripcionTexto.isBlank() -> {
                                    errorManual = "Escribe una breve descripción."
                                }
                                else -> {
                                    errorManual = null
                                    if (esIngreso) {
                                        viewModel.agregarIngreso(
                                            monto = monto,
                                            categoria = categoriaTexto.trim(),
                                            descripcion = descripcionTexto.trim()
                                        )
                                    } else {
                                        viewModel.agregarGasto(
                                            monto = monto,
                                            categoria = categoriaTexto.trim(),
                                            descripcion = descripcionTexto.trim()
                                        )
                                    }
                                    montoTexto = ""
                                    categoriaTexto = ""
                                    descripcionTexto = ""
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text(
                            text = if (esIngreso) "Guardar Ingreso" else "Guardar Gasto",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Encabezado de Ingresos
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ingresos",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipalMov
                )
                Text(
                    text = "${ingresos.size} registros",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextoSecundarioMov
                )
            }
        }

        if (ingresos.isEmpty()) {
            item {
                Surface(
                    color = SuperficieClaraMov,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BordeSutilMov),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no tienes ingresos registrados.",
                        color = TextoSecundarioMov,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(ingresos, key = { "ing_${it.id}" }) { item ->
                Surface(
                    color = SuperficieClaraMov,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BordeSutilMov),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(VerdeIngresoMov)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format(Locale.US, "+$%.2f", item.monto),
                                    color = VerdeIngresoMov,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Surface(
                                    color = VerdeFondoMov,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = item.categoria,
                                        color = VerdeIngresoMov,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.descripcion,
                                color = TextoPrincipalMov,
                                fontSize = 13.sp
                            )
                        }

                        Row {
                            TextButton(onClick = { abrirEditorIngreso(item) }) {
                                Text("Editar")
                            }
                            TextButton(onClick = { viewModel.eliminarIngreso(item.id) }) {
                                Text("Borrar", color = RojoGastoMov)
                            }
                        }
                    }
                }
            }
        }

        // Encabezado de Gastos
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gastos",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipalMov
                )
                Text(
                    text = "${gastos.size} registros",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextoSecundarioMov
                )
            }
        }

        if (gastos.isEmpty()) {
            item {
                Surface(
                    color = SuperficieClaraMov,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BordeSutilMov),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no tienes gastos registrados.",
                        color = TextoSecundarioMov,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(gastos, key = { "gas_${it.id}" }) { item ->
                Surface(
                    color = SuperficieClaraMov,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BordeSutilMov),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(RojoGastoMov)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format(Locale.US, "-$%.2f", item.monto),
                                    color = RojoGastoMov,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Surface(
                                    color = RojoFondoMov,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = item.categoria,
                                        color = RojoGastoMov,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.descripcion,
                                color = TextoPrincipalMov,
                                fontSize = 13.sp
                            )
                        }

                        Row {
                            TextButton(onClick = { abrirEditorGasto(item) }) {
                                Text("Editar")
                            }
                            TextButton(onClick = { viewModel.eliminarGasto(item.id) }) {
                                Text("Borrar", color = RojoGastoMov)
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de edición
    val actualEditando = editando
    if (actualEditando != null) {
        AlertDialog(
            onDismissRequest = { editando = null },
            title = {
                Text(
                    text = when (actualEditando) {
                        is MovimientoEditable.IngresoItem -> "Editar Ingreso"
                        is MovimientoEditable.GastoItem -> "Editar Gasto"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editMontoTexto,
                        onValueChange = {
                            editMontoTexto = it
                            errorEdicion = null
                        },
                        label = { Text("Monto ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editCategoriaTexto,
                        onValueChange = {
                            editCategoriaTexto = it
                            errorEdicion = null
                        },
                        label = { Text("Categoría") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDescripcionTexto,
                        onValueChange = {
                            editDescripcionTexto = it
                            errorEdicion = null
                        },
                        label = { Text("Descripción") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!errorEdicion.isNullOrBlank()) {
                        Text(
                            text = errorEdicion.orEmpty(),
                            color = RojoGastoMov,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val nuevoMonto = editMontoTexto.toDoubleOrNull()
                        when {
                            nuevoMonto == null || nuevoMonto <= 0.0 -> {
                                errorEdicion = "El monto debe ser mayor a $0."
                            }
                            editCategoriaTexto.isBlank() -> {
                                errorEdicion = "La categoría no puede estar vacía."
                            }
                            editDescripcionTexto.isBlank() -> {
                                errorEdicion = "La descripción no puede estar vacía."
                            }
                            else -> {
                                when (actualEditando) {
                                    is MovimientoEditable.IngresoItem -> {
                                        viewModel.actualizarIngreso(
                                            actualEditando.ingreso.copy(
                                                monto = nuevoMonto,
                                                categoria = editCategoriaTexto.trim(),
                                                descripcion = editDescripcionTexto.trim()
                                            )
                                        )
                                    }
                                    is MovimientoEditable.GastoItem -> {
                                        viewModel.actualizarGasto(
                                            actualEditando.gasto.copy(
                                                monto = nuevoMonto,
                                                categoria = editCategoriaTexto.trim(),
                                                descripcion = editDescripcionTexto.trim()
                                            )
                                        )
                                    }
                                }
                                editando = null
                            }
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editando = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}