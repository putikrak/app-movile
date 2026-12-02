package com.duoc.proyectoappmovil.data.remote

import com.duoc.proyectoappmovil.data.model.RecursoInfo
import retrofit2.http.GET

/** Endpoints de la API externa (https://jsonplaceholder.typicode.com). */
interface ExternalApiService {
    @GET("/posts")
    suspend fun getRecursos(): List<RecursoInfo>
}
