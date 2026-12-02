package com.example.barberia_app.remote.model

/**
 * Representa la entidad de una promoción u oferta especial disponible en la barbería.
 */
data class PromocionDto(
    val id: Int = 0,
    val titulo: String = "",
    val descuentoTexto: String = "",
    val validezTexto: String = "",
    val porcentajeDescuento: Int = 0,
    val diasValidos: String = "TODOS", // Ej: TODOS, LUNES, MARTES, FIN DE SEMANA
    val serviciosRequeridos: String = "",
    val activa: Boolean = false // true = vigente, false = inactiva
)