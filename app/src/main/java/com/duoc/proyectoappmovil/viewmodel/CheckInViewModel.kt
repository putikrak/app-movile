package com.duoc.proyectoappmovil.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.proyectoappmovil.data.RegistroEmocional
import com.duoc.proyectoappmovil.repository.RegistroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CheckInViewModel(
    private val repository: RegistroRepository = RegistroRepository()
) : ViewModel() {

    private val _historial = MutableStateFlow<List<RegistroEmocional>>(emptyList())
    val historial: StateFlow<List<RegistroEmocional>> = _historial.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init { cargar() }

    /** READ: trae el historial desde el microservicio. */
    fun cargar() {
        viewModelScope.launch {
            _cargando.value = true
            try {
                _historial.value = repository.listar()
                _error.value = null
            } catch (e: Exception) {
                _error.value = MENSAJE_SIN_CONEXION
            }
            _cargando.value = false
        }
    }

    /** CREATE: valida el nivel y guarda el registro. [onResultado] avisa a la pantalla si salió bien. */
    fun guardarRegistro(
        nivel: Int,
        etiqueta: String,
        categoria: String,
        nota: String,
        onResultado: (Boolean) -> Unit = {}
    ) {
        if (nivel !in 1..5 || categoria.isBlank()) {
            android.util.Log.e("CHECKIN_ERROR", "Validación local falló -> nivel=$nivel, etiqueta='$etiqueta', categoria='$categoria'")
            onResultado(false)
            return
        }
        viewModelScope.launch {
            try {
                val creado = repository.crear(RegistroEmocional(
                    nivelAnimo = nivel, etiquetaAnimo = etiqueta, categoria = categoria, nota = nota.trim()
                ))
                _historial.value = listOf(creado) + _historial.value
                _error.value = null
                onResultado(true)
            } catch (e: Exception) {
                android.util.Log.e("CHECKIN_ERROR", "Fallo al guardar: ${e.javaClass.simpleName}: ${e.message}", e)
                _error.value = "${e.javaClass.simpleName}: ${e.message}"
                onResultado(false)
            }
        }
    }

    /** UPDATE: cambia la nota de un registro existente. */
    fun editarNota(registro: RegistroEmocional, nuevaNota: String) {
        viewModelScope.launch {
            try {
                val actualizado = repository.actualizar(registro.copy(nota = nuevaNota.trim()))
                _historial.value = _historial.value.map { if (it.id == actualizado.id) actualizado else it }
                _error.value = null
            } catch (e: Exception) {
                _error.value = MENSAJE_SIN_CONEXION
            }
        }
    }

    /** DELETE */
    fun eliminar(id: Long) {
        viewModelScope.launch {
            try {
                repository.eliminar(id)
                _historial.value = _historial.value.filterNot { it.id == id }
                _error.value = null
            } catch (e: Exception) {
                _error.value = MENSAJE_SIN_CONEXION
            }
        }
    }

    companion object {
        const val MENSAJE_SIN_CONEXION =
            "No pudimos comunicarnos con el servidor. Revisa tu conexión e inténtalo de nuevo."
    }
}
