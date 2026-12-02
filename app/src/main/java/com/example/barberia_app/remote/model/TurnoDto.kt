package com.example.barberia_app.remote.model

import com.example.barberia_app.database.Entidades.Turno
import com.google.gson.annotations.SerializedName

/**
 * Objeto de transferencia de datos (DTO) que representa la entidad de un Turno para la comunicación con la API.
 */
data class TurnoDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("usuarioId") val usuarioId: Int,
    @SerializedName("barberoId") val barberoId: Int? = null,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("hora") val hora: String,
    @SerializedName("servicioDescripcion") val servicioDescripcion: String,
    @SerializedName("montoTotal") val montoTotal: Int,
    @SerializedName("estado") val estado: String // Valores posibles: pendiente, confirmado, cancelado, completado
) {
    fun toEntity(): Turno = Turno(
        idTurnos = id,
        usuarioId = usuarioId,
        barberoId = barberoId,
        fecha = fecha,
        hora = hora,
        serviciosResumen = servicioDescripcion,
        montoTotal = montoTotal,
        estado = estado
    )

    companion object {
        fun fromEntity(turno: Turno): TurnoDto = TurnoDto(
            id = turno.idTurnos,
            usuarioId = turno.usuarioId,
            barberoId = turno.barberoId,
            fecha = turno.fecha,
            hora = turno.hora,
            servicioDescripcion = turno.serviciosResumen,
            montoTotal = turno.montoTotal,
            estado = turno.estado
        )
    }
}