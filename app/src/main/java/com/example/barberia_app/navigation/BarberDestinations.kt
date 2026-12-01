package com.example.barberia_app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface BarberRoute : NavKey {
    @Serializable
    data object Login : BarberRoute

    @Serializable
    data object Register : BarberRoute

    @Serializable
    data object Home : BarberRoute

    @Serializable
    data object Turnos : BarberRoute

    @Serializable
    data object MisTurnos : BarberRoute

    @Serializable
    data object Ubicacion : BarberRoute

    @Serializable
    data object Perfil : BarberRoute

    @Serializable
    data object NewPassword : BarberRoute


}