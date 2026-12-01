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

    init {
        cargarServicios()
        cargarPromocionActiva()
    }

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

    val serviciosFiltrados: List<ServicioModel>
        get() = if (categoriaSeleccionada == "Todos") {
            listaServicios
        } else {
            listaServicios.filter { it.categoria == categoriaSeleccionada }
        }

    val servicioSeleccionados: List<ServicioModel>
        get() = listaServicios.filter { serviciosSeleccionadosIds.contains(it.id) }

    val cumpleRequisitosPromo: Boolean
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
        get() = servicioSeleccionados.sumOf { servicio ->
            servicio.precio.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
        }

    val totalMonto: Int
        get() {
            val promo = promoVigente
            return if (promoAplicada && promo != null && cumpleRequisitosPromo) {
                val factor = (100 - promo.porcentajeDescuento).coerceIn(0, 100) / 100.0
                (subtotalSinDescuento * factor).toInt()
            } else {
                subtotalSinDescuento
            }
        }

    fun aplicarOQuitarPromo() {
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

    fun onCategoriaSelected(categoria: String) {
        categoriaSeleccionada = categoria
    }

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

    fun limpiarSeleccion() {
        serviciosSeleccionadosIds = emptySet()
        promoAplicada = false
    }
}