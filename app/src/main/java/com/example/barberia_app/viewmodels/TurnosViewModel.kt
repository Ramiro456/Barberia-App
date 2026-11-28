package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.Entidades.Barbero
import com.example.barberia_app.database.Entidades.Turno
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.model.DiaModel
import com.example.barberia_app.model.ProfesionalModel
import com.example.barberia_app.screen.ServicioModel
import kotlinx.coroutines.launch

class TurnosViewModel(application: Application) : AndroidViewModel(application) {
    private val db = BarberiaDatabase.getInstance(application)
    private val barberoDao = db.barberoDao()
    private val turnoDao = db.turnoDao()

    private val horariosBase = listOf(
        "09:30", "10:30", "11:45", "12:30",
        "16:00", "17:15", "18:30", "19:45"
    )

    var profesionales by mutableStateOf(
        listOf(ProfesionalModel("0", "Cualquiera", "Disponible", "★", esCualquiera = true))
    )
        private set

    val diasDisponibles = listOf(
        DiaModel("LUN", "19", "Lun 19"),
        DiaModel("MAR", "20", "Mar 20"),
        DiaModel("MIÉ", "21", "Mié 21"),
        DiaModel("JUE", "22", "Jue 22"),
        DiaModel("VIE", "23", "Vie 23"),
        DiaModel("SÁB", "24", "Sáb 24")
    )

    var horariosDisponibles by mutableStateOf(horariosBase.map { it to true })
        private set

    var profesionalSelecionadoId by mutableStateOf("0")
        private set
    var diaSeleccionado by mutableStateOf(diasDisponibles[1]) //Martes 20 por defecto
        private set

    var horaSeleccionada by mutableStateOf<String?>("10:30")
        private set

    init {
        cargarBarberosYDisponibilidad()
    }

    fun cargarBarberosYDisponibilidad() {
        viewModelScope.launch {
            var barberosDb = barberoDao.getAll()

            if (barberosDb.isEmpty()) {
                barberoDao.insert(
                    Barbero(nombre = "Marcos", rol = "Master Barber", inicial = "M"),
                    Barbero(nombre = "Lucas", rol = "Estilista", inicial = "L")
                )
                barberosDb = barberoDao.getAll()

                val listaMapeada = mutableListOf(
                    ProfesionalModel("0", "Cualquiera", "Disponible", "★", esCualquiera = true)
                )
                listaMapeada.addAll(
                    barberosDb.map { b ->
                        ProfesionalModel(
                            id = b.idBarberos.toString(),
                            nombre = b.nombre,
                            rol = b.rol,
                            inicial = b.inicial
                        )
                    }
                )
                profesionales = listaMapeada
                actualizarHorariosDisponibles()
            }
        }
    }

    fun actualizarHorariosDisponibles(){
        viewModelScope.launch {
            val barberoIdInt = profesionalSelecionadoId.toIntOrNull() ?: 0
            val ocupadas = if (barberoIdInt > 0) {
                turnoDao.getHorasOcupadas(diaSeleccionado.fechaCompleta, barberoIdInt)
            } else {
                val barberosReales = profesionales.filter { !it.esCualquiera }
                if(barberosReales.isEmpty()){
                    emptyList()
                } else {
                    horariosBase.filter { hora ->
                        barberosReales.all { barbero ->
                            val bId = barbero.id.toIntOrNull() ?: 0
                            turnoDao.getHorasOcupadas(diaSeleccionado.fechaCompleta, bId).contains(hora)
                        }
                    }
                }
            }

            horariosDisponibles = horariosBase.map { hora ->
                hora to !ocupadas.contains(hora)
            }

            if (horaSeleccionada != null && ocupadas.contains(horaSeleccionada)) {
                horaSeleccionada = null
            }
        }
    }

    fun onProfesionalSelected(id: String){
        profesionalSelecionadoId = id
        actualizarHorariosDisponibles()
    }

    fun onDiaSelected(dia: DiaModel){
        diaSeleccionado = dia
        actualizarHorariosDisponibles()
    }

    fun onHoraSelected(hora: String){
        horaSeleccionada = hora
    }

    fun confirmarTurno(
        servicios: List<ServicioModel>,
        montoTotal: Int,
        onTurnoConfirmado: () -> Unit
    ) {
        val hora = horaSeleccionada ?: return
        val usuarioId = SesionManager.usuarioActual?.idUsuarios ?: return

        viewModelScope.launch {
            val barberoIdParaGuardar = profesionalSelecionadoId.toIntOrNull()?.takeIf { it > 0 }
            val resumen = if (servicios.isNotEmpty()) {
                servicios.joinToString(", ") { it.titulo }
            } else {
                "Servicio general"
            }

            val nuevoTurno = Turno(
                usuarioId = usuarioId,
                barberoId = barberoIdParaGuardar,
                fecha = diaSeleccionado.fechaCompleta,
                hora = hora,
                serviciosResumen = resumen,
                montoTotal = montoTotal,
                estado = "Confirmado"
            )
            turnoDao.insert(nuevoTurno)
            actualizarHorariosDisponibles()
            onTurnoConfirmado()
        }
    }

}