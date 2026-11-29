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

class NewPasswordViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = RetrofitClient.apiService
    var email by mutableStateOf("")
        private set

    var correoEnviado by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    // habilita el botón
    val botonHabilitado: Boolean
        get() = email.isNotBlank()

    fun onEmailChange(nuevoEmail: String) {
        email = nuevoEmail
        if (mensajeError != null) {
            mensajeError = null
        }
    }

    fun enviarEnlace() {
        if (!email.contains("@") || !email.contains(".")) {
            mensajeError = "Ingresa un correo electrónico válido"
            return
        }

        viewModelScope.launch {
            try {
                val existe = apiService.recoverPassword(mapOf("email" to email.trim()))
                if (existe) {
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

    fun resetearEstado() {
        email = ""
        correoEnviado = false
        mensajeError = null
    }
}