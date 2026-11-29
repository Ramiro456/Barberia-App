package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.barberia_app.screen.ServicioModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.Entidades.Servicio
import com.example.barberia_app.remote.RetrofitClient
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

    init {
        cargarServicios()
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
    val serviciosFiltrados: List<ServicioModel>
        get() = if (categoriaSeleccionada == "Todos") {
            listaServicios
        } else {
            listaServicios.filter { it.categoria == categoriaSeleccionada }
        }

    val servicioSeleccionados: List<ServicioModel>
        get() = listaServicios.filter { serviciosSeleccionadosIds.contains(it.id) }

    val totalMonto: Int
        get() = servicioSeleccionados.sumOf { servicio ->
            servicio.precio.replace("[^0-9]".toRegex(),"").toIntOrNull() ?: 0
        }

    fun onCategoriaSelected(categoria: String){
        categoriaSeleccionada = categoria
    }

    fun toggleSeleccionServicio(servicioId: String){
        serviciosSeleccionadosIds = if (serviciosSeleccionadosIds.contains(servicioId)) {
            serviciosSeleccionadosIds - servicioId
        } else {
            serviciosSeleccionadosIds + servicioId
        }
    }

    fun limpiarSeleccion() {
        serviciosSeleccionadosIds = emptySet()
    }
}