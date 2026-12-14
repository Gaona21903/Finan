package com.finan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finan.app.ui.screens.HomeScreen
import com.finan.app.ui.screens.LoginScreen
import com.finan.app.ui.screens.MovimientosScreen
import com.finan.app.ui.screens.PlaneacionScreen
import com.finan.app.viewmodel.FinanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FinanApp()
            }
        }
    }
}

@Composable
fun FinanApp(viewModel: FinanViewModel = viewModel()) {
    val autenticado by viewModel.usuarioAutenticado.collectAsState()
    var tabSeleccionada by remember { mutableIntStateOf(0) }

    LaunchedEffect(autenticado) {
        if (autenticado) {
            viewModel.cargarTodosLosDatos()
        }
    }

    if (!autenticado) {
        LoginScreen(viewModel = viewModel)
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = tabSeleccionada == 0,
                        onClick = { tabSeleccionada = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") }
                    )
                    NavigationBarItem(
                        selected = tabSeleccionada == 1,
                        onClick = { tabSeleccionada = 1 },
                        icon = { Icon(Icons.Default.List, contentDescription = "Movimientos") },
                        label = { Text("Movimientos") }
                    )
                    NavigationBarItem(
                        selected = tabSeleccionada == 2,
                        onClick = { tabSeleccionada = 2 },
                        icon = { Icon(Icons.Default.Star, contentDescription = "Metas") },
                        label = { Text("Metas") }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (tabSeleccionada) {
                    0 -> HomeScreen(viewModel = viewModel)
                    1 -> MovimientosScreen(viewModel = viewModel)
                    2 -> PlaneacionScreen(viewModel = viewModel)
                }
            }
        }
    }
}