package com.example.barberia_app.remote.model

import com.example.barberia_app.database.Entidades.Barbero
import com.google.gson.annotations.SerializedName

data class BarberoDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("inicial") val inicial: String
) {
    fun toEntity(): Barbero = Barbero(
        idBarberos = id,
        nombre = nombre,
        rol = rol,
        inicial = inicial
    )
}