package com.duoc.proyectoappmovil.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.proyectoappmovil.ui.theme.NavyPrincipal
import com.duoc.proyectoappmovil.viewmodel.RecursosUiState
import com.duoc.proyectoappmovil.viewmodel.RecursosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecursosScreen(viewModel: RecursosViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recursos informativos") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when (val e = estado) {
                is RecursosUiState.Cargando -> CircularProgressIndicator()
                is RecursosUiState.Error -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(e.mensaje)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.cargar() }) { Text("Reintentar") }
                }
                is RecursosUiState.Exito -> LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                ) {
                    item {
                        Text(
                            "Contenido de prueba. No reemplaza la atención profesional.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    items(e.recursos) { r ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(r.title, style = MaterialTheme.typography.titleMedium, color = NavyPrincipal)
                                Spacer(Modifier.height(4.dp))
                                Text(r.body, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
