package com.duoc.proyectoappmovil.repository

import com.duoc.proyectoappmovil.data.model.RecursoInfo
import com.duoc.proyectoappmovil.data.remote.ExternalApiService
import com.duoc.proyectoappmovil.data.remote.RetrofitInstance

/** Recibe el servicio por constructor: así en los tests se reemplaza con un mock (MockK). */
class RecursoRepository(
    private val api: ExternalApiService = RetrofitInstance.externalApi
) {
    suspend fun obtenerRecursos(limite: Int = 10): List<RecursoInfo> =
        api.getRecursos().take(limite)
}
