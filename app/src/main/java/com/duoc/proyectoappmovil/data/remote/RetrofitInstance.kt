package com.duoc.proyectoappmovil.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Singleton con la configuración de Retrofit: API externa + microservicios propios. */
object RetrofitInstance {


    const val BACKEND_HOST = "http://10.0.2.2"

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    /** API externa pública (JSONPlaceholder). */
    val externalApi: ExternalApiService by lazy {
        retrofit("https://jsonplaceholder.typicode.com/").create(ExternalApiService::class.java)
    }

    /** Microservicio propio: registros emocionales. */
    val registrosApi: RegistrosApi by lazy {
        retrofit("$BACKEND_HOST:8081/").create(RegistrosApi::class.java)
    }

    /** Microservicio propio: profesionales y citas. */
    val citasApi: CitasApi by lazy {
        retrofit("$BACKEND_HOST:8082/").create(CitasApi::class.java)
    }
}
