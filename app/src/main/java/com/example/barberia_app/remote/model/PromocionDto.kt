package com.example.barberia_app.remote.model

data class PromocionDto(
    val id: Int = 0,
    val titulo: String = "",
    val descuentoTexto: String = "",
    val validezTexto: String = "",
    val porcentajeDescuento: Int = 0,
    val diasValidos: String = "TODOS",
    val serviciosRequeridos: String = "",
    val activa: Boolean = false
)