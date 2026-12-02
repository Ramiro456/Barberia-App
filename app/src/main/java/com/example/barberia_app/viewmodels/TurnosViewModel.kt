package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.model.DiaModel
import com.example.barberia_app.model.ProfesionalModel
import com.example.barberia_app.remote.RetrofitClient
import com.example.barberia_app.remote.model.TurnoDto
import com.example.barberia_app.screen.ServicioModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.example.barberia_app.components.NotificationHelper
import com.example.barberia_app.remote.model.ListaEsperaDto

/**
 * ViewModel encargado de gestionar la lógica de reserva de turnos, disponibilidad de profesionales
 * y la lista de espera de la aplicación.
 * @param application La instancia de la aplicación para acceder a recursos y contexto.
 */
class TurnosViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = RetrofitClient.apiService

    private val horariosBase = listOf(
        "09:30", "10:30", "11:45", "12:30",
        "16:00", "17:15", "18:30", "19:45"
    )

    var profesionales by mutableStateOf(
        listOf(ProfesionalModel("0", "Cualquiera", "Disponible", "★", esCualquiera = true))
    )
        private set

    val diasDisponibles: List<DiaModel> = generarProximosDiasHabiles(cantidadDias = 14)

    var horariosDisponibles by mutableStateOf(horariosBase.map { it to true })
        private set

    var profesionalSelecionadoId by mutableStateOf("0")
        private set

    var diaSeleccionado by mutableStateOf(diasDisponibles.first())
        private set

    var horaSeleccionada by mutableStateOf<String?>(horariosBase.first()) // "09:30" por defecto
        private set

    var mostrarDialogoConfirmacion by mutableStateOf(false)
        private set

    var resumenTurnoConfirmado by mutableStateOf("")
        private set

    init {
        cargarBarberosYDisponibilidad()
    }

    private fun generarProximosDiasHabiles(cantidadDias: Int): List<DiaModel> {
        val localeEs = Locale("es", "AR")
        val calendario = Calendar.getInstance()
        val listaDias = mutableListOf<DiaModel>()

        val formatoDiaCorto = SimpleDateFormat("EEE", localeEs)
        val formatoNumero = SimpleDateFormat("dd", localeEs)
        val formatoFechaDb = SimpleDateFormat("dd/MM/yyyy", localeEs)
        val formatoMesAnio = SimpleDateFormat("MMMM yyyy", localeEs)

        while (listaDias.size < cantidadDias) {
            // Se omiten los domingos de la lista de días disponibles
            if (calendario.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                val diaCortoSinPunto = formatoDiaCorto.format(calendario.time)
                    .replace(".", "")
                    .uppercase(localeEs)
                val diaCapitalizado = diaCortoSinPunto.lowercase(localeEs)
                    // Capitalización de la primera letra para presentación visual
                    .replaceFirstChar { it.titlecase(localeEs) }

                val numero = formatoNumero.format(calendario.time)
                val fechaDb = "$diaCapitalizado ${formatoFechaDb.format(calendario.time)}"
                val mesAnio = formatoMesAnio.format(calendario.time)
                    .replaceFirstChar { it.titlecase(localeEs) }

                listaDias.add(
                    DiaModel(
                        diaNombre = diaCortoSinPunto,
                        numero = numero,
                        fechaCompleta = fechaDb,
                        mesAnio = mesAnio
                    )
                )
            }
            calendario.add(Calendar.DAY_OF_YEAR, 1)
        }
        return listaDias
    }

    /**
     * Obtiene la lista de barberos desde el servidor y actualiza el estado de profesionales.
     */
    fun cargarBarberosYDisponibilidad() {
        viewModelScope.launch {
            try {
                val barberosApi = apiService.getBarberos()
                val listaMapeada = mutableListOf(
                    ProfesionalModel("0", "Cualquiera", "Disponible", "★", esCualquiera = true)
                )
                // Mapeo de DTO de API a modelo de vista
                listaMapeada.addAll(
                    barberosApi.map { b ->
                        ProfesionalModel(
                            id = b.id.toString(),
                            nombre = b.nombre,
                            rol = b.rol,
                            inicial = b.inicial
                        )
                    }
                )
                profesionales = listaMapeada
                actualizarHorariosDisponibles()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Consulta los turnos ocupados en el servidor y cruza los datos con los horarios base
     * para determinar qué franjas horarias están libres.
     */
    fun actualizarHorariosDisponibles() {
        viewModelScope.launch {
            try {
                val barberoIdInt = profesionalSelecionadoId.toIntOrNull()?.takeIf { it > 0 }
                // Traemos todos los turnos activos de esa fecha para evaluar disponibilidad
                val turnosOcupados = apiService.getTurnosOcupados(
                    fecha = diaSeleccionado.fechaCompleta,
                    barberoId = null
                ).filter { !it.estado.equals("Cancelado", ignoreCase = true) }

                val ocupadas: List<String> = if (barberoIdInt != null) {
                    // Ocupado si ese barbero ya tiene turno a esa hora o hay un turno general sin barbero
                    turnosOcupados
                        .filter { it.barberoId == barberoIdInt || it.barberoId == null }
                        .map { it.hora }
                } else {
                    val barberosReales = profesionales.filter { !it.esCualquiera }
                    horariosBase.filter { hora ->
                        val hayTurnoGeneral = turnosOcupados.any { it.barberoId == null && it.hora == hora }
                        // Si se selecciona "Cualquiera", el horario está ocupado solo si todos los barberos están llenos o hay un bloqueo general
                        val todosBarberosOcupados = barberosReales.isNotEmpty() && barberosReales.all { barbero ->
                            val bId = barbero.id.toIntOrNull() ?: 0
                            turnosOcupados.any { it.barberoId == bId && it.hora == hora }
                        }
                        hayTurnoGeneral || todosBarberosOcupados
                    }
                }

                horariosDisponibles = horariosBase.map { hora ->
                    hora to !ocupadas.contains(hora)
                }

                // Si la hora marcada quedó ocupada (o es null), selecciona el primer horario libre
                if (horaSeleccionada == null || ocupadas.contains(horaSeleccionada)) {
                    horaSeleccionada = horariosDisponibles.firstOrNull { it.second }?.first
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Actualiza el profesional seleccionado y recalcula la disponibilidad horaria.
     * @param id Identificador del profesional seleccionado.
     */
    fun onProfesionalSelected(id: String) {
        profesionalSelecionadoId = id
        actualizarHorariosDisponibles()
    }

    /**
     * Actualiza el día seleccionado y recalcula la disponibilidad horaria.
     * @param dia Modelo del día seleccionado.
     */
    fun onDiaSelected(dia: DiaModel) {
        diaSeleccionado = dia
        actualizarHorariosDisponibles()
    }

    /**
     * Actualiza la hora seleccionada para el turno.
     * @param hora Cadena que representa la hora (ej: "09:30").
     */
    fun onHoraSelected(hora: String) {
        horaSeleccionada = hora
    }

    /**
     * Envía la solicitud de reserva de turno al servidor.
     * @param servicios Lista de servicios seleccionados por el usuario.
     * @param montoTotal Costo total de los servicios seleccionados.
     */
    fun confirmarTurno(
        servicios: List<ServicioModel>,
        montoTotal: Int
    ) {
        val hora = horaSeleccionada ?: return
        val usuarioId = SesionManager.usuarioActual?.idUsuarios ?: return
        if (servicios.isEmpty()) return

        viewModelScope.launch {
            try {
                val barberoIdParaGuardar = profesionalSelecionadoId.toIntOrNull()?.takeIf { it > 0 }
                val nombreBarbero = profesionales.find { it.id == profesionalSelecionadoId }?.nombre ?: "Cualquiera"
                val resumen = servicios.joinToString(", ") { it.titulo }

                val nuevoTurnoDto = TurnoDto(
                    usuarioId = usuarioId,
                    barberoId = barberoIdParaGuardar,
                    fecha = diaSeleccionado.fechaCompleta,
                    hora = hora,
                    servicioDescripcion = resumen,
                    montoTotal = montoTotal,
                    estado = "Confirmado"
                )
                apiService.crearTurno(nuevoTurnoDto)
                actualizarHorariosDisponibles()

                resumenTurnoConfirmado = "Tu reserva para ${diaSeleccionado.fechaCompleta} a las $hora hs con $nombreBarbero fue registrada con éxito."
                mostrarDialogoConfirmacion = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Cierra el diálogo de éxito tras confirmar un turno.
     * @param onTurnoConfirmado Callback a ejecutar al cerrar el diálogo.
     */
    fun cerrarDialogoConfirmacion(onTurnoConfirmado: () -> Unit) {
        mostrarDialogoConfirmacion = false
        onTurnoConfirmado()
    }

    // Estado para controlar la visibilidad del diálogo de lista de espera
    var mostrarDialogoListaEspera by mutableStateOf(false)
        private set

    // Resumen del registro exitoso en lista de espera
    var resumenListaEspera by mutableStateOf("")
        private set

    /**
     * Registra al usuario en la lista de espera para un día y rango horario específicos.
     * @param servicios Servicios que el usuario desea realizarse.
     * @param montoTotal Monto estimado.
     */
    fun unirseAListaDeEspera(
        servicios: List<ServicioModel>,
        montoTotal: Int,
        fechaPreferida: String,
        franjas: List<String>
    ) {
        val emailUsuario = SesionManager.usuarioActual?.email ?: return
        if (servicios.isEmpty()) return

        viewModelScope.launch {
            try {
                val nombreBarbero = profesionales.find { it.id == profesionalSelecionadoId }?.nombre ?: "Cualquiera"
                val serviciosTexto = servicios.joinToString(" + ") { it.titulo }
                val franjasTexto = franjas.joinToString(", ")

                val solicitud = ListaEsperaDto(
                    usuarioEmail = emailUsuario,
                    servicios = serviciosTexto,
                    montoTotal = montoTotal.toDouble(),
                    profesional = nombreBarbero,
                    fechaPreferida = fechaPreferida,
                    franjaHoraria = franjasTexto
                )

                apiService.unirseListaEspera(solicitud)

                resumenListaEspera = "Te anotamos en la lista de espera para $serviciosTexto con $nombreBarbero el $fechaPreferida ($franjasTexto)."
                mostrarDialogoListaEspera = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Cierra el diálogo de lista de espera.
     * @param onConfirmado Callback a ejecutar al cerrar el diálogo.
     */
    fun cerrarDialogoListaEspera(onConfirmado: () -> Unit) {
        mostrarDialogoListaEspera = false
        onConfirmado()
    }

    /**
     * Verifica si existen solicitudes en lista de espera cuyo estado haya cambiado a "TURNO_LIBERADO"
     * y dispara notificaciones locales.
     */
    fun verificarTurnosLiberadosEnEspera() {
        val emailUsuario = SesionManager.usuarioActual?.email ?: return

        viewModelScope.launch {
            try {
                val lista = apiService.obtenerListaEsperaUsuario(emailUsuario)
                val liberados = lista.filter { it.estado == "TURNO_LIBERADO" }

                liberados.forEach { item ->
                    NotificationHelper.mostrarTurnoLiberado(
                        context = getApplication(),
                        idNotificacion = (item.id ?: System.currentTimeMillis()).toInt(),
                        servicios = item.servicios,
                        profesional = item.profesional,
                        fecha = item.fechaPreferida,
                        hora = item.horaLiberada ?: "Horario disponible"
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}