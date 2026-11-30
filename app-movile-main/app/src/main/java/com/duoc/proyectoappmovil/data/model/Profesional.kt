package com.duoc.proyectoappmovil.data.model

data class Profesional(
    val id: Long,
    val nombre: String,
    val especialidad: String,
    val modalidad: String,
    val horariosDisponibles: List<String>
)
