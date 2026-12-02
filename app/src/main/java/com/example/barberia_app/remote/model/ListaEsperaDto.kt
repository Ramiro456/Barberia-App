package com.example.barberia_app.remote.model

/**
 * Representa la entidad de la lista de espera en el sistema, utilizada para gestionar
 * a los usuarios que aguardan por un turno liberado.
 */
data class ListaEsperaDto(
    val id: Long? = null,
    val usuarioEmail: String,
    val servicios: String,
    val montoTotal: Double,
    val profesional: String,
    val fechaPreferida: String,
    val franjaHoraria: String,
    val estado: String = "EN_ESPERA", // Valores posibles: EN_ESPERA, NOTIFICADO, CANCELADO, CONFIRMADO
    val horaLiberada: String? = null
)