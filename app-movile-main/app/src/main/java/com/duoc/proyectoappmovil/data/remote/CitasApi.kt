package com.duoc.proyectoappmovil.data.remote

import com.duoc.proyectoappmovil.data.model.Cita
import com.duoc.proyectoappmovil.data.model.Profesional
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio citas-service (puerto 8082). */
interface CitasApi {
    @GET("api/profesionales") suspend fun profesionales(): List<Profesional>
    @GET("api/citas") suspend fun listarCitas(): List<Cita>
    @POST("api/citas") suspend fun crearCita(@Body cita: Cita): Cita
    @PUT("api/citas/{id}") suspend fun actualizarCita(@Path("id") id: Long, @Body cita: Cita): Cita
    @DELETE("api/citas/{id}") suspend fun eliminarCita(@Path("id") id: Long)
}
