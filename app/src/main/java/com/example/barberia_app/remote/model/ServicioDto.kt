package com.example.barberia_app.remote.model

import com.example.barberia_app.database.Entidades.Servicio
import com.google.gson.annotations.SerializedName

data class ServicioDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("detalles") val detalles: String,
    @SerializedName("precio") val precio: Int,
    @SerializedName("categoria") val categoria: String
) {
    fun toEntity(): Servicio = Servicio(
        idServicios = id,
        titulo = titulo,
        detalles = detalles,
        precio = precio,
        categoria = categoria
    )
}