package com.example.barberia_app.model

enum class TipoNotificacion {
    TURNO_LIBRE,
    TURNO_CONFIRMADO,
    TURNO_CANCELADO,
    EN_ESPERA
}

data class NotificacionUi(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val fechaHora: String,
    val fechaLlegada: String,
    val tipo: TipoNotificacion,
    val leida: Boolean = false
)