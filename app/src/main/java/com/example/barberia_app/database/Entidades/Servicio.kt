package com.example.barberia_app.database.Entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servicios")
data class Servicio(
    @PrimaryKey(autoGenerate = true) val idServicios: Int = 0,
    @ColumnInfo(name = "titulo") val titulo: String,
    @ColumnInfo(name = "detalles") val detalles: String,
    @ColumnInfo(name = "precio") val precio: Int,
    @ColumnInfo(name = "categoria") val categoria: String
)