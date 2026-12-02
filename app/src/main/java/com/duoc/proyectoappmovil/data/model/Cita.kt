package com.duoc.proyectoappmovil.data.model

data class Cita(
    val id: Long = 0,
    val profesionalId: Long,
    val profesionalNombre: String = "",
    val horario: String,
    val estado: String = "AGENDADA",   // AGENDADA | CANCELADA
    val creadaEn: String = ""
)
