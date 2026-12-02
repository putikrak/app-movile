package com.duoc.proyectoappmovil.data.remote

import com.duoc.proyectoappmovil.data.RegistroEmocional
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio registros-service (puerto 8081). */
interface RegistrosApi {
    @GET("api/registros") suspend fun listar(): List<RegistroEmocional>
    @POST("api/registros") suspend fun crear(@Body registro: RegistroEmocional): RegistroEmocional
    @PUT("api/registros/{id}") suspend fun actualizar(@Path("id") id: Long, @Body registro: RegistroEmocional): RegistroEmocional
    @DELETE("api/registros/{id}") suspend fun eliminar(@Path("id") id: Long)
}
