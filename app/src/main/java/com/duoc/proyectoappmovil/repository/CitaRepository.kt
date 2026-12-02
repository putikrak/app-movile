package com.duoc.proyectoappmovil.repository

import com.duoc.proyectoappmovil.data.model.Cita
import com.duoc.proyectoappmovil.data.model.Profesional
import com.duoc.proyectoappmovil.data.remote.CitasApi
import com.duoc.proyectoappmovil.data.remote.RetrofitInstance

class CitaRepository(
    private val api: CitasApi = RetrofitInstance.citasApi
) {
    suspend fun profesionales(): List<Profesional> = api.profesionales()
    suspend fun citas(): List<Cita> = api.listarCitas()

    /** Agenda una cita para un profesional en un horario de su lista. */
    suspend fun agendar(profesional: Profesional, horario: String): Cita =
        api.crearCita(Cita(profesionalId = profesional.id, horario = horario))

    suspend fun cancelar(cita: Cita): Cita = api.actualizarCita(cita.id, cita.copy(estado = "CANCELADA"))
    suspend fun eliminar(id: Long) = api.eliminarCita(id)
}
