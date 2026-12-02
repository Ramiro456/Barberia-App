package com.example.barberia_app.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * ViewModel encargado de gestionar y exponer la información sobre los horarios de atención de la barbería.
 */
class HorarioViewModel : ViewModel() {

    /**
     * Representa el modelo de datos para un rango de días y su respectivo horario.
     *
     * @param dias Rango de días de atención (ej. "Lunes a Viernes").
     * @param horario Rango de horas de atención.
     * @param destacado Indica si este horario debe resaltarse en la interfaz.
     */
    data class HorarioModel(
        val dias: String,
        val horario: String,
        val destacado: Boolean = false
    )

    /**
     * Lista estática que contiene la configuración predefinida de horarios de la barbería.
     */
    val listaHorarios = listOf(
        // El horario principal se marca como destacado para la UI
        HorarioModel("Martes a Sábados", "09:00 - 21:00 hs", destacado = true),
        HorarioModel("Lunes", "14:00 - 20:00 hs"),
        HorarioModel("Domingos", "Cerrado")
    )

    /**
     * Estado reactivo que indica si el local se encuentra actualmente abierto o cerrado.
     */
    var estaAbierto by mutableStateOf(true)
        private set

    /**
     * Devuelve una representación textual amigable del estado de apertura del local.
     *
     * @return "Abierto ahora" si el local está abierto, de lo contrario "Cerrado".
     */
    val textoEstadoLocal: String
        get() = if (estaAbierto) "Abierto ahora" else "Cerrado" // Selección de etiqueta según el estado booleano

    /**
     * Actualiza el estado de apertura del local.
     *
     * @param abierto Nuevo estado que define si el local está abierto.
     */
    fun actualizarEstadoLocal(abierto: Boolean) {
        estaAbierto = abierto // Actualiza la propiedad observable
    }
}