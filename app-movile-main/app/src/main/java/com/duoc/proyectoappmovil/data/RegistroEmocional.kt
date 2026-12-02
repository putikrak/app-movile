package com.duoc.proyectoappmovil.data

/** Registro emocional (sintético). El id y la fecha los asigna el microservicio al crear. */
data class RegistroEmocional(
    val id: Long = 0,
    val nivelAnimo: Int,             // 1 a 5 (Muy bajo a Excelente)
    val etiquetaAnimo: String,       // Ej: "Excelente", "Neutro"
    val categoria: String,           // Ej: "Estudios", "Trabajo", "Sueño"
    val nota: String = "",           // Nota u observación personal (opcional)
    val fechaHora: String = ""
)
