package com.finan.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finan.app.viewmodel.FinanViewModel

private val FondoBlancoLogin = Color.White
private val SuperficieClaraLogin = Color(0xFFF8FAFC)
private val BordeSutilLogin = Color(0xFFE2E8F0)
private val TextoPrincipalLogin = Color(0xFF0F172A)
private val TextoSecundarioLogin = Color(0xFF64748B)
private val AcentoLogin = Color(0xFF0284C7)
private val ErrorLogin = Color(0xFFBE123C)

@Composable
fun LoginScreen(viewModel: FinanViewModel) {
    val cargando by viewModel.cargando.collectAsState()
    val mensajeEstado by viewModel.mensajeEstado.collectAsState()

    var esRegistro by remember { mutableStateOf(false) }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var ocultarPass by remember { mutableStateOf(true) }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoBlancoLogin)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Encabezado
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "FINAN // ACCESO",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AcentoLogin,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = if (esRegistro) "Crear cuenta" else "Iniciar sesión",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextoPrincipalLogin
                )
                Text(
                    text = if (esRegistro) {
                        "Registra tu correo para guardar tus finanzas en la nube."
                    } else {
                        "Accede a tu panel, movimientos, metas y asesor con IA."
                    },
                    fontSize = 14.sp,
                    color = TextoSecundarioLogin
                )
            }

            // Tarjeta principal del formulario
            Surface(
                color = SuperficieClaraLogin,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BordeSutilLogin),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !esRegistro,
                            onClick = {
                                esRegistro = false
                                errorValidacion = null
                            },
                            label = { Text("Iniciar sesión") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = esRegistro,
                            onClick = {
                                esRegistro = true
                                errorValidacion = null
                            },
                            label = { Text("Registrarse") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it
                            errorValidacion = null
                        },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contrasena,
                        onValueChange = {
                            contrasena = it
                            errorValidacion = null
                        },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = if (ocultarPass) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { ocultarPass = !ocultarPass }) {
                                Text(
                                    text = if (ocultarPass) "Ver" else "Ocultar",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!errorValidacion.isNullOrBlank()) {
                        Text(
                            text = errorValidacion.orEmpty(),
                            color = ErrorLogin,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (!mensajeEstado.isNullOrBlank()) {
                        Surface(
                            color = ErrorLogin.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ErrorLogin.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mensajeEstado.orEmpty(),
                                color = ErrorLogin,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val correoLimpio = correo.trim()
                            when {
                                correoLimpio.isBlank() || !correoLimpio.contains("@") -> {
                                    errorValidacion = "Ingresa un correo electrónico válido."
                                }
                                contrasena.length < 6 -> {
                                    errorValidacion = "La contraseña debe tener al menos 6 caracteres."
                                }
                                else -> {
                                    errorValidacion = null
                                    if (esRegistro) {
                                        viewModel.registrarUsuario(correoLimpio, contrasena)
                                    } else {
                                        viewModel.iniciarSesion(correoLimpio, contrasena)
                                    }
                                }
                            }
                        },
                        enabled = !cargando,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcentoLogin,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = if (esRegistro) "Crear cuenta" else "Entrar a FINAN",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}