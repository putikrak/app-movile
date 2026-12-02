package com.duoc.proyectoappmovil.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.duoc.proyectoappmovil.ui.screens.CheckInScreen
import com.duoc.proyectoappmovil.ui.screens.EmergenciaScreen
import com.duoc.proyectoappmovil.ui.screens.HistorialScreen
import com.duoc.proyectoappmovil.ui.screens.HomeScreen
import com.duoc.proyectoappmovil.ui.screens.OnboardingScreen
import com.duoc.proyectoappmovil.ui.screens.OrientacionScreen
import com.duoc.proyectoappmovil.ui.screens.ProfesionalesScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.proyectoappmovil.ui.screens.RecursosScreen
import com.duoc.proyectoappmovil.viewmodel.CheckInViewModel
import com.duoc.proyectoappmovil.viewmodel.ProfesionalesViewModel
import com.duoc.proyectoappmovil.viewmodel.RecursosViewModel

@Composable
fun AppNavigation() {
    var pantallaActual by rememberSaveable { mutableStateOf("onboarding") }
    val checkInViewModel: CheckInViewModel = viewModel()
    val listaHistorial by checkInViewModel.historial.collectAsState()
    val errorHistorial by checkInViewModel.error.collectAsState()

    when (pantallaActual) {
        "onboarding" -> {
            OnboardingScreen(
                onIngresar = {
                    pantallaActual = "home"
                }
            )
        }
        "home" -> {
            HomeScreen(
                onNavegarA = { ruta ->
                    pantallaActual = ruta
                }
            )
        }
        "checkin" -> {
            CheckInScreen(
                onGuardar = { nivel, etiqueta, categoria, nota, onResultado ->
                    checkInViewModel.guardarRegistro(nivel, etiqueta, categoria, nota, onResultado)
                },
                onVolver = {
                    pantallaActual = "home"
                }
            )
        }
        "historial" -> {
            LaunchedEffect(Unit) { checkInViewModel.cargar() }
            HistorialScreen(
                historial = listaHistorial,
                error = errorHistorial,
                onReintentar = { checkInViewModel.cargar() },
                onEditarNota = { registro, nota -> checkInViewModel.editarNota(registro, nota) },
                onEliminar = { id -> checkInViewModel.eliminar(id) },
                onVolver = {
                    pantallaActual = "home"
                }
            )
        }
        "orientacion" -> {
            OrientacionScreen(
                onVolver = {
                    pantallaActual = "home"
                }
            )
        }
        "profesionales" -> {
            val profesionalesViewModel: ProfesionalesViewModel = viewModel()
            LaunchedEffect(Unit) { profesionalesViewModel.cargar() }
            ProfesionalesScreen(
                viewModel = profesionalesViewModel,
                onVolver = { pantallaActual = "home" }
            )
        }
        "recursos" -> {
            val recursosViewModel: RecursosViewModel = viewModel()
            RecursosScreen(viewModel = recursosViewModel, onVolver = { pantallaActual = "home" })
        }
        "emergencia" -> {
            EmergenciaScreen(
                onVolver ={
                    pantallaActual = "home"
                }
            )
        }
        else -> {
            HomeScreen(
                onNavegarA = { ruta ->
                    pantallaActual = ruta
                }
            )
        }
    }
}