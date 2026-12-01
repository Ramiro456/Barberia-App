package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.Entidades.Turno
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.remote.RetrofitClient
import com.example.barberia_app.remote.model.UsuarioDto
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = RetrofitClient.apiService

    var nombreUsuario by mutableStateOf("Invitado")
        private set

    var emailUsuario by mutableStateOf("")
        private set

    var telefono by mutableStateOf("")
        private set

    var recordatoriosWhatsApp by mutableStateOf(true)
        private set

    var listaTurnos by mutableStateOf<List<Turno>>(emptyList())
        private set

    var nombresBarberos by mutableStateOf(emptyMap<Int, String>())
        private set

    var guardandoDatos by mutableStateOf(false)
        private set

    var mensajePerfil by mutableStateOf<String?>(null)
        private set

    val inicialUsuario: String
        get() = nombreUsuario.firstOrNull()?.uppercase() ?: "U"

    // Criterio real: 3 o más turnos confirmados/completados (no cancelados)
    val turnosValidosCount: Int
        get() = listaTurnos.count { !it.estado.equals("Cancelado", ignoreCase = true) }

    val esClienteFrecuente: Boolean
        get() = turnosValidosCount >= 3

    val etiquetaCategoriaCliente: String
        get() = when {
            turnosValidosCount >= 3 -> "Cliente Frecuente"
            turnosValidosCount >= 1 -> "Cliente Regular ($turnosValidosCount/3)"
            else -> "Cliente Nuevo"
        }

    init {
        cargarDatosPerfil()
    }

    fun cargarDatosPerfil() {
        val usuario = SesionManager.usuarioActual
        if (usuario != null) {
            nombreUsuario = "${usuario.nombre} ${usuario.apellido}".trim()
            emailUsuario = usuario.email
            telefono = usuario.telefono

            viewModelScope.launch {
                try {
                    val barberos = apiService.getBarberos()
                    nombresBarberos = barberos.associate { it.id to it.nombre }

                    val turnosDto = apiService.getTurnosByUsuario(usuario.idUsuarios)
                    listaTurnos = turnosDto.map { it.toEntity() }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun actualizarDatosPersonales(
        nuevoNombre: String,
        nuevoApellido: String,
        nuevoEmail: String,
        nuevoTelefono: String,
        nuevaPassword: String,
        onSuccess: () -> Unit
    ) {
        val usuarioActual = SesionManager.usuarioActual ?: return
        if (nuevoNombre.isBlank() || nuevoApellido.isBlank() || nuevoEmail.isBlank() || nuevoTelefono.isBlank()) {
            mensajePerfil = "Completá todos los campos obligatorios."
            return
        }

        viewModelScope.launch {
            guardandoDatos = true
            mensajePerfil = null
            try {
                val passwordFinal = nuevaPassword.trim().ifBlank { null }
                val dtoActualizado = UsuarioDto(
                    id = usuarioActual.idUsuarios,
                    nombre = nuevoNombre.trim(),
                    apellido = nuevoApellido.trim(),
                    email = nuevoEmail.trim(),
                    telefono = nuevoTelefono.trim(),
                    password = passwordFinal
                )

                val respuesta = apiService.updateUser(usuarioActual.idUsuarios, dtoActualizado)

                SesionManager.usuarioActual = usuarioActual.copy(
                    nombre = respuesta.nombre,
                    apellido = respuesta.apellido,
                    email = respuesta.email,
                    telefono = respuesta.telefono,
                    password = passwordFinal ?: usuarioActual.password
                )

                nombreUsuario = "${respuesta.nombre} ${respuesta.apellido}".trim()
                emailUsuario = respuesta.email
                telefono = respuesta.telefono
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                mensajePerfil = "No se pudieron guardar los cambios. Revisá los datos."
            } finally {
                guardandoDatos = false
            }
        }
    }

    fun limpiarMensaje() {
        mensajePerfil = null
    }

    fun toggleRecordatorios(activo: Boolean) {
        recordatoriosWhatsApp = activo
    }

    fun cancelarTurno(turno: Turno) {
        viewModelScope.launch {
            try {
                apiService.cancelarTurno(turno.idTurnos)
                cargarDatosPerfil()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun cerrarSesion(onLogout: () -> Unit) {
        SesionManager.cerrarSesion()
        onLogout()
    }
}