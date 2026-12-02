package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.remote.RetrofitClient
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica para la recuperación de contraseña.
 * Gestiona el estado del formulario de envío de enlace de recuperación y la comunicación con la API.
 *
 * @param application La instancia de la aplicación para el AndroidViewModel.
 */
class NewPasswordViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = RetrofitClient.apiService
    var email by mutableStateOf("")
        private set

    var correoEnviado by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    /**
     * Determina si el botón de envío debe estar habilitado basándose en si el campo de email no está vacío.
     */
    val botonHabilitado: Boolean
        get() = email.isNotBlank()

    /**
     * Actualiza el valor del email y limpia el mensaje de error actual.
     *
     * @param nuevoEmail El nuevo texto ingresado por el usuario.
     */
    fun onEmailChange(nuevoEmail: String) {
        email = nuevoEmail
        if (mensajeError != null) {
            mensajeError = null // Limpia el error al empezar a escribir de nuevo
        }
    }

    /**
     * Ejecuta el proceso de envío del enlace de recuperación al servidor.
     * Valida el formato básico del correo antes de realizar la petición.
     */
    fun enviarEnlace() {
        // Validación básica de formato de correo electrónico
        if (!email.contains("@") || !email.contains(".")) {
            mensajeError = "Ingresa un correo electrónico válido"
            return
        }

        viewModelScope.launch {
            try {
                // Llama al servicio remoto para verificar el correo y enviar el enlace
                val existe = apiService.recoverPassword(mapOf("email" to email.trim()))
                if (existe) {
                    // Si el correo existe en el sistema, se marca como enviado exitosamente
                    mensajeError = null
                    correoEnviado = true
                } else {
                    mensajeError = "No existe una cuenta registrada con ese correo"
                    correoEnviado = false
                }
            } catch (e: Exception) {
                mensajeError = "No se pudo conectar con el servidor"
                correoEnviado = false
            }
        }
    }

    /**
     * Restablece todas las variables de estado del ViewModel a sus valores iniciales.
     */
    fun resetearEstado() {
        email = ""
        correoEnviado = false
        mensajeError = null
    }
}