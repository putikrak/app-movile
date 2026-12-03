package com.duoc.proyectoappmovil.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {


    const val BACKEND_HOST = "http://127.0.0.1"

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val externalApi: ExternalApiService by lazy {
        retrofit("https://jsonplaceholder.typicode.com/").create(ExternalApiService::class.java)
    }

    val registrosApi: RegistrosApi by lazy {
        retrofit("$BACKEND_HOST:8081/").create(RegistrosApi::class.java)
    }

    val citasApi: CitasApi by lazy {
        retrofit("$BACKEND_HOST:8082/").create(CitasApi::class.java)
    }
}
