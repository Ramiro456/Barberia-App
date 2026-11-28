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
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val servicioDao = BarberiaDatabase.getInstance(application).servicioDao()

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
            var serviciosDb = servicioDao.getAll()

            //Respaldo por si la tabla esta vacia se inserta el catalogo
            if (serviciosDb.isEmpty()) {
                servicioDao.insert(
                    Servicio(titulo = "Corte Fade / Degradé", detalles = "45 min • Tijera y máquina", precio = 10000, categoria = "Cortes"),
                    Servicio(titulo = "Corte Tradicional", detalles = "35 min • Solo tijera o máquina", precio = 7500, categoria = "Cortes"),
                    Servicio(titulo = "Perfilado de Barba", detalles = "30 min • Navaja", precio = 5000, categoria = "Barba"),
                    Servicio(titulo = "Corte + Barba Completo", detalles = "75 min • Servicio integral", precio = 14500, categoria = "Combos")
                )
                serviciosDb = servicioDao.getAll()
            }

            val formatoMoneda = NumberFormat.getIntegerInstance(Locale("es", "AR"))
            listaServicios = serviciosDb.map { entidad ->
                ServicioModel(
                    id = entidad.idServicios.toString(),
                    titulo = entidad.titulo,
                    detalles = entidad.detalles,
                    precio = "$${formatoMoneda.format(entidad.precio)}",
                    categoria = entidad.categoria
                )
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
}