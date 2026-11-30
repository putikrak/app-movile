package com.duoc.proyectoappmovil.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.proyectoappmovil.data.model.RecursoInfo
import com.duoc.proyectoappmovil.repository.RecursoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RecursosUiState {
    data object Cargando : RecursosUiState
    data class Exito(val recursos: List<RecursoInfo>) : RecursosUiState
    data class Error(val mensaje: String) : RecursosUiState
}

class RecursosViewModel(
    private val repository: RecursoRepository = RecursoRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<RecursosUiState>(RecursosUiState.Cargando)
    val estado: StateFlow<RecursosUiState> = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = RecursosUiState.Cargando
            _estado.value = try {
                RecursosUiState.Exito(repository.obtenerRecursos())
            } catch (e: Exception) {
                // Conectividad variable (caso 3.3): mostramos un mensaje claro, no se cae la app
                RecursosUiState.Error("No pudimos cargar los recursos. Revisa tu conexión e inténtalo de nuevo.")
            }
        }
    }
}
