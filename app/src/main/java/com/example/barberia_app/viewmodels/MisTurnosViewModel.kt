package com.example.barberia_app.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.remote.RetrofitClient
import com.example.barberia_app.remote.model.BarberoDto
import com.example.barberia_app.remote.model.ListaEsperaDto
import com.example.barberia_app.remote.model.TurnoDto
import kotlinx.coroutines.launch
import kotlin.collections.emptyMap

class MisTurnosViewModel : ViewModel() {
    private val apiService = RetrofitClient.apiService

    var tabSeleccionada by mutableIntStateOf(0) // 0: Próximos, 1: En espera, 2: Historial
        private set

    var cargando by mutableStateOf(false)
        private set

    var turnosConfirmados by mutableStateOf<List<TurnoDto>>(emptyList())
        private set

    var turnosHistorial by mutableStateOf<List<TurnoDto>>(emptyList())
        private set

    var listaEsperaActiva by mutableStateOf<List<ListaEsperaDto>>(emptyList())
        private set

    var turnosLiberados by mutableStateOf<List<ListaEsperaDto>>(emptyList())
        private set

    var mapaBarberos by mutableStateOf(mapOf<Int, String>())
        private set

    var mensajeFeedback by mutableStateOf<String?>(null)
        private set

    fun seleccionarTab(index: Int) {
        tabSeleccionada = index
    }

    fun limpiarMensaje() {
        mensajeFeedback = null
    }

    fun cargarDatos() {
        val usuario = SesionManager.usuarioActual ?: return
        val usuarioId = usuario.idUsuarios
        val email = usuario.email

        viewModelScope.launch {
            cargando = true
            try {
                val barberos: List<BarberoDto> = apiService.getBarberos()
                mapaBarberos = barberos.associate { it.id to it.nombre }

                val todosLosTurnos = apiService.getTurnosByUsuario(usuarioId)
                turnosConfirmados = todosLosTurnos.filter {
                    it.estado.equals("Confirmado", ignoreCase = true)
                }
                turnosHistorial = todosLosTurnos.filter {
                    !it.estado.equals("Confirmado", ignoreCase = true)
                }

                val esperas = apiService.obtenerListaEsperaUsuario(email)
                turnosLiberados = esperas.filter { it.estado == "TURNO_LIBERADO" }
                listaEsperaActiva = esperas.filter { it.estado == "EN_ESPERA" }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                cargando = false
            }
        }
    }

    fun confirmarCupoLiberado(idEspera: Long) {
        val usuarioId = SesionManager.usuarioActual?.idUsuarios ?: return
        viewModelScope.launch {
            try {
                apiService.confirmarCupoListaEspera(idEspera, usuarioId)
                mensajeFeedback = "¡Turno confirmado! Ya figura en tus próximos turnos."
                cargarDatos()
            } catch (e: Exception) {
                e.printStackTrace()
                mensajeFeedback = "No se pudo confirmar el turno. Puede que otro cliente lo haya tomado."
                cargarDatos()
            }
        }
    }

    fun salirDeListaEspera(idEspera: Long) {
        viewModelScope.launch {
            try {
                apiService.eliminarListaEspera(idEspera)
                mensajeFeedback = "Solicitud eliminada de la lista de espera."
                cargarDatos()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun cancelarTurno(turnoId: Int) {
        viewModelScope.launch {
            try {
                apiService.cancelarTurno(turnoId)
                mensajeFeedback = "Turno cancelado correctamente."
                cargarDatos()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}