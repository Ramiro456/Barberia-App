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

/**
 * ViewModel encargado de gestionar el perfil del usuario, su historial de turnos
 * y la lógica de fidelización dentro de la aplicación.
 *
 * @param application La instancia de la aplicación.
 */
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

    // Filtra los turnos que no han sido cancelados para el conteo de beneficios
    val turnosValidosCount: Int
        get() = listaTurnos.count { !it.estado.equals("Cancelado", ignoreCase = true) }

    // Define si el usuario aplica a la categoría de cliente frecuente (3 o más turnos)
    val esClienteFrecuente: Boolean
        get() = turnosValidosCount >= 3

    // Determina el texto descriptivo según el volumen de turnos válidos
    val etiquetaCategoriaCliente: String
        get() = when {
            // Criterio para cliente frecuente, regular o nuevo
            turnosValidosCount >= 3 -> "Cliente Frecuente"
            turnosValidosCount >= 1 -> "Cliente Regular ($turnosValidosCount/3)"
            else -> "Cliente Nuevo"
        }

    init {
        cargarDatosPerfil()
    }

    /**
     * Recupera la información del usuario desde la sesión y consulta la API para
     * obtener el historial de turnos y la lista de barberos.
     */
    fun cargarDatosPerfil() {
        val usuario = SesionManager.usuarioActual
        if (usuario != null) {
            // Sincroniza los datos básicos del usuario desde la sesión local
            nombreUsuario = "${usuario.nombre} ${usuario.apellido}".trim()
            emailUsuario = usuario.email
            telefono = usuario.telefono

            viewModelScope.launch {
                try {
                    // Mapea los nombres de barberos para facilitar la visualización en la lista de turnos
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

    /**
     * Envía una solicitud de actualización de los datos del usuario al servidor.
     *
     * @param nuevoNombre El nombre actualizado.
     * @param nuevoApellido El apellido actualizado.
     * @param nuevoEmail El correo electrónico actualizado.
     * @param nuevoTelefono El número de contacto actualizado.
     * @param nuevaPassword La nueva contraseña (opcional).
     * @param onSuccess Callback que se ejecuta tras una actualización exitosa.
     */
    fun actualizarDatosPersonales(
        nuevoNombre: String,
        nuevoApellido: String,
        nuevoEmail: String,
        nuevoTelefono: String,
        nuevaPassword: String,
        onSuccess: () -> Unit
    ) {
        val usuarioActual = SesionManager.usuarioActual ?: return
        // Validación de campos obligatorios antes de realizar la petición
        if (nuevoNombre.isBlank() || nuevoApellido.isBlank() || nuevoEmail.isBlank() || nuevoTelefono.isBlank()) {
            mensajePerfil = "Completá todos los campos obligatorios."
            return
        }

        viewModelScope.launch {
            guardandoDatos = true
            mensajePerfil = null
            try {
                // Si la contraseña está vacía, se envía como nula para no sobreescribirla en el backend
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

                // Actualiza la sesión global con la respuesta del servidor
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

    /**
     * Elimina el mensaje de error o éxito actual en la interfaz de perfil.
     */
    fun limpiarMensaje() {
        mensajePerfil = null
    }

    /**
     * Cambia el estado de preferencia para recibir recordatorios por WhatsApp.
     *
     * @param activo True si se desea activar, false en caso contrario.
     */
    fun toggleRecordatorios(activo: Boolean) {
        recordatoriosWhatsApp = activo
    }

    /**
     * Solicita la cancelación de un turno específico y refresca el perfil.
     *
     * @param turno El objeto [Turno] que se desea cancelar.
     */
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

    /**
     * Cierra la sesión del usuario actual y ejecuta la navegación de salida.
     *
     * @param onLogout Callback para navegar a la pantalla de Login.
     */
    fun cerrarSesion(onLogout: () -> Unit) {
        SesionManager.cerrarSesion()
        onLogout()
    }
}