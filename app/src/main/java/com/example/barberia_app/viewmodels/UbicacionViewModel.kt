package com.example.barberia_app.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * ViewModel encargado de gestionar la información de ubicación de la sucursal
 * y el estado de los permisos de geolocalización del usuario.
 */
class UbicacionViewModel : ViewModel() {

    // Datos fijos de la sucursal
    val nombreSucursal = "DIRECCIÓN CENTRAL"
    val direccion = "Av. Belgrano Sur 1420"
    val zona = "Centro • Santiago del Estero"
    val telefonoWhatsApp = "+5493851234567" // Reemplazar por el número real

    // Estados observables
    var ubicacionUsuario by mutableStateOf<String?>(null)
        private set

    var permisoUbicacionDenegado by mutableStateOf(false)
        private set

    /**
     * Actualiza las coordenadas de ubicación del usuario y restablece el estado de permisos.
     *
     * @param latitud La latitud obtenida mediante el servicio de ubicación.
     * @param longitud La longitud obtenida mediante el servicio de ubicación.
     */
    fun actualizarUbicacion(latitud: Double, longitud: Double) {
        // Se formatea la ubicación a una cadena de texto para su representación en la UI
        ubicacionUsuario = "Lat: $latitud, Lon: $longitud"
        permisoUbicacionDenegado = false
    }

    /**
     * Cambia el estado del ViewModel para reflejar que el usuario ha rechazado los permisos.
     * Limpia cualquier dato de ubicación almacenado anteriormente.
     */
    fun onPermisoDenegado() {
        // Se activa la bandera de permiso denegado y se invalida la ubicación actual
        permisoUbicacionDenegado = true
        ubicacionUsuario = null
    }
}