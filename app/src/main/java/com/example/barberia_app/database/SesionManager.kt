package com.example.barberia_app.database

import androidx.compose.runtime.mutableStateOf
import com.example.barberia_app.database.Entidades.Usuario
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object SesionManager {
    var usuarioActual by mutableStateOf<Usuario?>(null)

    fun cerrarSesion(){
        usuarioActual = null
    }
}