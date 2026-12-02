package com.example.barberia_app.database

import androidx.compose.runtime.mutableStateOf
import com.example.barberia_app.database.Entidades.Usuario
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Gestor de sesión global de la aplicación.
 * Se encarga de almacenar y administrar el estado del usuario autenticado actualmente,
 * permitiendo el acceso reactivo a sus datos en toda la interfaz a través de Compose.
 */
object SesionManager {
    // Estado reactivo que almacena la información del usuario logueado o null si no hay sesión activa
    var usuarioActual by mutableStateOf<Usuario?>(null)

    fun cerrarSesion(){
        // Restablece el estado a null para cerrar la sesión y disparar la recomposición en la UI
        usuarioActual = null
    }
}