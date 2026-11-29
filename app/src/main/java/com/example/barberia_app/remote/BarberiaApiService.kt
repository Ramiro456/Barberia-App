package com.example.barberia_app.remote

import com.example.barberia_app.remote.model.BarberoDto
import com.example.barberia_app.remote.model.ServicioDto
import com.example.barberia_app.remote.model.TurnoDto
import com.example.barberia_app.remote.model.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BarberiaApiService {

    // Usuarios
    @GET("users")
    suspend fun getUsers(): List<UsuarioDto>

    @POST("users")
    suspend fun registerUser(@Body usuario: UsuarioDto): UsuarioDto

    @GET("users/login")
    suspend fun login(
        @Query("email") email: String,
        @Query("password") password: String
    ): UsuarioDto

    @POST("users/recover")
    suspend fun recoverPassword(@Body body: Map<String, String>): Boolean

    // Servicios
    @GET("servicios")
    suspend fun getServicios(): List<ServicioDto>

    // Barberos
    @GET("barberos")
    suspend fun getBarberos(): List<BarberoDto>

    // Turnos
    @GET("turnos/usuario/{usuarioId}")
    suspend fun getTurnosByUsuario(@Path("usuarioId") usuarioId: Int): List<TurnoDto>

    @GET("turnos/ocupados")
    suspend fun getTurnosOcupados(
        @Query("fecha") fecha: String,
        @Query("barberoId") barberoId: Int? = null
    ): List<TurnoDto>

    @POST("turnos")
    suspend fun crearTurno(@Body turno: TurnoDto): TurnoDto

    @PUT("turnos/{id}/cancelar")
    suspend fun cancelarTurno(@Path("id") id: Int): TurnoDto
}