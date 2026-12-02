package com.example.barberia_app.remote.model

import com.example.barberia_app.database.Entidades.Usuario
import com.google.gson.annotations.SerializedName

/**
 * DTO que representa la entidad de un Usuario para la comunicación con la API.
 */
data class UsuarioDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("email") val email: String,
    @SerializedName("telefono") val telefono: String,
    @SerializedName("password") val password: String? = null
) {
    fun toEntity(): Usuario = Usuario(
        idUsuarios = id,
        nombre = nombre,
        apellido = apellido,
        email = email,
        telefono = telefono,
        password = password ?: ""
    )
}