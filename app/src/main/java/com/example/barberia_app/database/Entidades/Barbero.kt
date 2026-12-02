package com.example.barberia_app.database.Entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa la entidad de un barbero dentro de la tabla "barberos".
 */
@Entity(tableName = "barberos")
data class Barbero(
    @PrimaryKey(autoGenerate = true) val idBarberos: Int = 0,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "rol") val rol: String,
    @ColumnInfo(name = "inicial") val inicial: String
)