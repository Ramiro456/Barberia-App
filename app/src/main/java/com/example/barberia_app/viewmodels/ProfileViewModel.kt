package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.Entidades.Turno
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.remote.RetrofitClient
import kotlinx.coroutines.launch
import kotlin.collections.emptyMap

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

    val inicialUsuario: String
        get() = nombreUsuario.firstOrNull()?.uppercase() ?: "U"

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

    fun cerrarSesion(onLogout: () -> Unit){
        SesionManager.cerrarSesion()
        onLogout()
    }
}