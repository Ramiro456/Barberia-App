package com.example.barberia_app.database.Entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa la entidad de la tabla "usuarios" en la base de datos.
 * Almacena la información de registro y credenciales de los clientes o personal.
 */
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val idUsuarios: Int = 0,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "apellido") val apellido: String,
    @ColumnInfo(name = "email") val email: String,
    @ColumnInfo(name = "telefono") val telefono: String,
    @ColumnInfo(name = "password") val password: String
)