package com.example.barberia_app.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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