package com.example.barberia_app.remote.model

data class ListaEsperaDto(
    val id: Long? = null,
    val usuarioEmail: String,
    val servicios: String,
    val montoTotal: Double,
    val profesional: String,
    val fechaPreferida: String,
    val franjaHoraria: String,
    val estado: String = "EN_ESPERA",
    val horaLiberada: String? = null
)