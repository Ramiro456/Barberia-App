package com.example.barberia_app.database.Entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Representa la entidad de la tabla "turnos" en la base de datos, almacenando las citas programadas.
 */
@Entity(tableName = "turnos",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuarios"],
            childColumns = ["usuario_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Barbero::class,
            parentColumns = ["idBarberos"],
            childColumns = ["barbero_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ])
data class Turno(
    @PrimaryKey(autoGenerate = true) val idTurnos: Int = 0,
    @ColumnInfo(name = "usuario_id") val usuarioId: Int,
    @ColumnInfo(name = "barbero_id") val barberoId: Int?,
    @ColumnInfo(name = "fecha") val fecha: String,
    @ColumnInfo(name = "hora") val hora: String,
    @ColumnInfo(name = "servicios_descripcion") val serviciosResumen: String,
    @ColumnInfo(name = "monto_total") val montoTotal: Int,
    @ColumnInfo(name = "estado") val estado: String = "Confirmado" // Valores: Confirmado, Finalizado, Cancelado
)