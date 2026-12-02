package com.example.barberia_app.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente Singleton de Retrofit configurado para gestionar la comunicación con el servidor backend.
 * Centraliza la configuración de red y proporciona una instancia única de [BarberiaApiService]
 * para realizar peticiones HTTP a través de la aplicación.
 */
object RetrofitClient {
    // 10.0.2.2 apunta al localhost:8080 del PC desde el emulador Android
    private const val BASE_URL = "http://localhost:8080/"

    val apiService: BarberiaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BarberiaApiService::class.java)
    }
}