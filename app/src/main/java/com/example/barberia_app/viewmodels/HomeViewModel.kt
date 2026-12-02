package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.remote.RetrofitClient
import com.example.barberia_app.remote.model.PromocionDto
import com.example.barberia_app.screen.ServicioModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import android.content.Context
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.model.NotificacionUi
import com.example.barberia_app.model.TipoNotificacion
import java.text.SimpleDateFormat
import java.util.Date

/**
 * ViewModel encargado de la lógica de la pantalla principal (Home).
 * Gestiona la lista de servicios, promociones vigentes y el sistema de notificaciones del usuario.
 *
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = RetrofitClient.apiService

    var listaServicios by mutableStateOf<List<ServicioModel>>(emptyList())
        private set
    var categoriaSeleccionada by mutableStateOf("Todos")
        private set
    var serviciosSeleccionadosIds by mutableStateOf(setOf<String>())
        private set

    var promoVigente by mutableStateOf<PromocionDto?>(null)
        private set
    var promoAplicada by mutableStateOf(false)
        private set

    private val prefsNotificaciones = application.getSharedPreferences(
        "notificaciones_leidas_prefs",
        Context.MODE_PRIVATE
    )

    var notificaciones by mutableStateOf<List<NotificacionUi>>(emptyList())
        private set

    val cantidadSinLeer: Int
        get() = notificaciones.count { !it.leida }

    init {
        cargarServicios()
        cargarPromocionActiva()
        cargarNotificacionesUsuario()
    }

    /**
     * Recupera y procesa las notificaciones del usuario desde la API y el almacenamiento local.
     * Incluye estados de lista de espera y estados de turnos (confirmados/cancelados).
     */
    fun cargarNotificacionesUsuario() {
        val usuario = SesionManager.usuarioActual ?: return

        viewModelScope.launch {
            val userKey = usuario.idUsuarios
            val idsLeidos = prefsNotificaciones.getStringSet(
                "leidas_$userKey",
                emptySet()
            ) ?: emptySet()

            // Función interna para persistir o recuperar el timestamp de recepción de una notificación
            fun obtenerTimestampLlegada(idNotif: String): Long {
                val prefKey = "ts_${userKey}_$idNotif"
                val guardado = prefsNotificaciones.getLong(prefKey, 0L)
                return if (guardado > 0L) {
                    guardado
                } else {
                    val ahora = System.currentTimeMillis()
                    prefsNotificaciones.edit().putLong(prefKey, ahora).apply()
                    ahora
                }
            }

            val formatoLlegada = SimpleDateFormat("dd/MM • HH:mm", Locale("es", "AR"))
            val listaConTiempo = mutableListOf<Pair<Long, NotificacionUi>>()

            // 1. Eventos de Lista de Espera
            try {
                val listaEspera = apiService.obtenerListaEsperaUsuario(usuario.email)
                listaEspera.forEach { item ->
                    val itemId = item.id ?: return@forEach
                    when {
                        item.estado.equals("TURNO_LIBERADO", ignoreCase = true) -> {
                            val idNotif = "espera_libre_$itemId"
                            val ts = obtenerTimestampLlegada(idNotif)
                            listaConTiempo.add(
                                ts to NotificacionUi(
                                    id = idNotif,
                                    titulo = "¡Turno libre disponible!",
                                    descripcion = "Cupo para ${item.servicios} con ${item.profesional}.",
                                    fechaHora = "${item.fechaPreferida} - ${item.horaLiberada ?: "Horario disponible"}",
                                    fechaLlegada = formatoLlegada.format(Date(ts)),
                                    tipo = TipoNotificacion.TURNO_LIBRE,
                                    leida = idsLeidos.contains(idNotif)
                                )
                            )
                        }
                        item.estado.equals("EN_ESPERA", ignoreCase = true) -> {
                            val idNotif = "espera_activa_$itemId"
                            val ts = obtenerTimestampLlegada(idNotif)
                            listaConTiempo.add(
                                ts to NotificacionUi(
                                    id = idNotif,
                                    titulo = "En lista de espera",
                                    descripcion = "Buscando lugar para ${item.servicios} (${item.franjaHoraria}) con ${item.profesional}.",
                                    fechaHora = item.fechaPreferida,
                                    fechaLlegada = formatoLlegada.format(Date(ts)),
                                    tipo = TipoNotificacion.EN_ESPERA,
                                    leida = idsLeidos.contains(idNotif)
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 2. Eventos de Turnos (Confirmados y Cancelados)
            try {
                val turnos = apiService.getTurnosByUsuario(userKey)
                turnos.forEach { turno ->
                    when {
                        turno.estado.equals("Confirmado", ignoreCase = true) -> {
                            val idNotif = "turno_conf_${turno.id}"
                            val ts = obtenerTimestampLlegada(idNotif)
                            listaConTiempo.add(
                                ts to NotificacionUi(
                                    id = idNotif,
                                    titulo = "Turno confirmado",
                                    descripcion = "${turno.servicioDescripcion} • $${turno.montoTotal}",
                                    fechaHora = "${turno.fecha} - ${turno.hora} hs",
                                    fechaLlegada = formatoLlegada.format(Date(ts)),
                                    tipo = TipoNotificacion.TURNO_CONFIRMADO,
                                    leida = idsLeidos.contains(idNotif)
                                )
                            )
                        }
                        turno.estado.equals("Cancelado", ignoreCase = true) -> {
                            val idNotif = "turno_canc_${turno.id}"
                            val ts = obtenerTimestampLlegada(idNotif)
                            listaConTiempo.add(
                                ts to NotificacionUi(
                                    id = idNotif,
                                    titulo = "Turno cancelado",
                                    descripcion = "Se canceló tu reserva de ${turno.servicioDescripcion}.",
                                    fechaHora = "${turno.fecha} - ${turno.hora} hs",
                                    fechaLlegada = formatoLlegada.format(Date(ts)),
                                    tipo = TipoNotificacion.TURNO_CANCELADO,
                                    leida = idsLeidos.contains(idNotif)
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Ordena las notificaciones por fecha de llegada descendente y ID
            notificaciones = listaConTiempo
                .sortedWith(
                    compareByDescending<Pair<Long, NotificacionUi>> { it.first }
                        .thenByDescending { it.second.id }
                )
                .map { it.second }
        }
    }

    /**
     * Marca todas las notificaciones actuales como leídas en las preferencias compartidas.
     */
    fun marcarTodasComoLeidas() {
        val usuario = SesionManager.usuarioActual ?: return
        val nuevosIds = notificaciones.map { it.id }.toSet()
        prefsNotificaciones.edit()
            .putStringSet("leidas_${usuario.idUsuarios}", nuevosIds)
            .apply()
        notificaciones = notificaciones.map { it.copy(leida = true) }
    }

    /**
     * Obtiene la lista de servicios disponibles desde el servidor y los formatea para la UI.
     */
    fun cargarServicios() {
        viewModelScope.launch {
            try {
                val serviciosApi = apiService.getServicios()
                val formatoMoneda = NumberFormat.getIntegerInstance(Locale("es", "AR"))
                listaServicios = serviciosApi.map { dto ->
                    ServicioModel(
                        id = dto.id.toString(),
                        titulo = dto.titulo,
                        detalles = dto.detalles,
                        precio = "$${formatoMoneda.format(dto.precio)}",
                        categoria = dto.categoria
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Consulta la API para obtener la promoción activa en el momento.
     */
    fun cargarPromocionActiva() {
        viewModelScope.launch {
            try {
                val response = apiService.getPromocionActiva()
                promoVigente = if (response.isSuccessful) response.body() else null
                if (promoVigente == null) {
                    promoAplicada = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                promoVigente = null
                promoAplicada = false
            }
        }
    }

    /**
     * Retorna la lista de servicios filtrada según la categoría seleccionada.
     */
    val serviciosFiltrados: List<ServicioModel>
        get() = if (categoriaSeleccionada == "Todos") {
            listaServicios
        } else {
            listaServicios.filter { it.categoria == categoriaSeleccionada }
        }

    val servicioSeleccionados: List<ServicioModel>
        /**
         * Retorna los objetos de servicio que han sido marcados por el usuario.
         */
        get() = listaServicios.filter { serviciosSeleccionadosIds.contains(it.id) }

    val cumpleRequisitosPromo: Boolean
        /**
         * Verifica si los servicios seleccionados cumplen con las condiciones de la promoción vigente.
         */
        get() {
            val promo = promoVigente ?: return false
            if (promo.serviciosRequeridos.isBlank()) return servicioSeleccionados.isNotEmpty()

            val requeridos = promo.serviciosRequeridos.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            return requeridos.all { req ->
                servicioSeleccionados.any { servicio ->
                    servicio.titulo.contains(req, ignoreCase = true) ||
                            servicio.categoria.contains(req, ignoreCase = true)
                }
            }
        }

    val subtotalSinDescuento: Int
        /**
         * Calcula la suma de los precios de los servicios seleccionados sin aplicar descuentos.
         */
        get() = servicioSeleccionados.sumOf { servicio ->
            // Extrae solo los números del string de precio para realizar el cálculo
            servicio.precio.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
        }

    val totalMonto: Int
        /**
         * Calcula el monto total final aplicando el descuento de la promoción si corresponde.
         */
        get() {
            val promo = promoVigente
            return if (promoAplicada && promo != null && cumpleRequisitosPromo) {
                val factor = (100 - promo.porcentajeDescuento).coerceIn(0, 100) / 100.0 // Convierte porcentaje a factor multiplicador
                (subtotalSinDescuento * factor).toInt()
            } else {
                subtotalSinDescuento
            }
        }

    fun aplicarOQuitarPromo() {
        /**
         * Activa o desactiva la aplicación de la promoción.
         * Si faltan servicios requeridos, intenta agregarlos automáticamente a la selección.
         */
        val promo = promoVigente ?: return
        if (promoAplicada) {
            promoAplicada = false
            return
        }

        if (!cumpleRequisitosPromo && promo.serviciosRequeridos.isNotBlank()) {
            val requeridos = promo.serviciosRequeridos.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val nuevosIds = serviciosSeleccionadosIds.toMutableSet()
            requeridos.forEach { req ->
                val encontrado = listaServicios.firstOrNull { servicio ->
                    servicio.titulo.contains(req, ignoreCase = true) ||
                            servicio.categoria.contains(req, ignoreCase = true)
                }
                encontrado?.let { nuevosIds.add(it.id) }
            }
            serviciosSeleccionadosIds = nuevosIds
        }

        if (serviciosSeleccionadosIds.isNotEmpty()) {
            promoAplicada = true
        }
    }

    /**
     * Actualiza la categoría de filtrado de servicios.
     * @param categoria Nombre de la categoría seleccionada.
     */
    fun onCategoriaSelected(categoria: String) {
        categoriaSeleccionada = categoria
    }

    /**
     * Agrega o quita un servicio de la selección actual.
     * Si se quita un servicio y la promo deja de ser válida, se desactiva automáticamente.
     * @param servicioId Identificador único del servicio.
     */
    fun toggleSeleccionServicio(servicioId: String) {
        serviciosSeleccionadosIds = if (serviciosSeleccionadosIds.contains(servicioId)) {
            serviciosSeleccionadosIds - servicioId
        } else {
            serviciosSeleccionadosIds + servicioId
        }

        if (promoAplicada && !cumpleRequisitosPromo) {
            promoAplicada = false
        }
    }

    /**
     * Reinicia la selección de servicios y desactiva cualquier promoción aplicada.
     */
    fun limpiarSeleccion() {
        serviciosSeleccionadosIds = emptySet()
        promoAplicada = false
    }
}