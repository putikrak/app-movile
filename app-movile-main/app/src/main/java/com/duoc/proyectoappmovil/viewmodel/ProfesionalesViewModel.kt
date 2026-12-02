package com.duoc.proyectoappmovil.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.proyectoappmovil.data.model.Cita
import com.duoc.proyectoappmovil.data.model.Profesional
import com.duoc.proyectoappmovil.repository.CitaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ProfesionalesViewModel(
    private val repository: CitaRepository = CitaRepository()
) : ViewModel() {

    private val _profesionales = MutableStateFlow<List<Profesional>>(emptyList())
    val profesionales: StateFlow<List<Profesional>> = _profesionales.asStateFlow()

    private val _citas = MutableStateFlow<List<Cita>>(emptyList())
    val citas: StateFlow<List<Cita>> = _citas.asStateFlow()

    /** Mensaje para mostrar al usuario (éxito o error). */
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            try {
                _profesionales.value = repository.profesionales()
                _citas.value = repository.citas()
                _mensaje.value = null
            } catch (e: Exception) {
                _mensaje.value = SIN_CONEXION
            }
        }
    }

    fun agendar(profesional: Profesional, horario: String) {
        viewModelScope.launch {
            try {
                val cita = repository.agendar(profesional, horario)
                _citas.value = listOf(cita) + _citas.value
                _mensaje.value = "¡Cita agendada con ${profesional.nombre} ($horario)!"
            } catch (e: HttpException) {
                _mensaje.value = if (e.code() == 409) "Ese horario ya fue tomado. Elige otro." else SIN_CONEXION
            } catch (e: Exception) {
                _mensaje.value = SIN_CONEXION
            }
        }
    }

    fun cancelar(cita: Cita) {
        viewModelScope.launch {
            try {
                val actualizada = repository.cancelar(cita)
                _citas.value = _citas.value.map { if (it.id == actualizada.id) actualizada else it }
                _mensaje.value = "Cita cancelada."
            } catch (e: Exception) {
                _mensaje.value = SIN_CONEXION
            }
        }
    }

    fun eliminar(cita: Cita) {
        viewModelScope.launch {
            try {
                repository.eliminar(cita.id)
                _citas.value = _citas.value.filterNot { it.id == cita.id }
                _mensaje.value = "Cita eliminada."
            } catch (e: Exception) {
                _mensaje.value = SIN_CONEXION
            }
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }

    companion object {
        const val SIN_CONEXION = "No pudimos comunicarnos con el servidor. Revisa tu conexión e inténtalo de nuevo."
    }
}
