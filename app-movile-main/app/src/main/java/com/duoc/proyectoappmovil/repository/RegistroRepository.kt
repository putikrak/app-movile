package com.duoc.proyectoappmovil.repository

import com.duoc.proyectoappmovil.data.RegistroEmocional
import com.duoc.proyectoappmovil.data.remote.RegistrosApi
import com.duoc.proyectoappmovil.data.remote.RetrofitInstance

class RegistroRepository(
    private val api: RegistrosApi = RetrofitInstance.registrosApi
) {
    suspend fun listar(): List<RegistroEmocional> = api.listar()
    suspend fun crear(registro: RegistroEmocional): RegistroEmocional = api.crear(registro)
    suspend fun actualizar(registro: RegistroEmocional): RegistroEmocional = api.actualizar(registro.id, registro)
    suspend fun eliminar(id: Long) = api.eliminar(id)
}
