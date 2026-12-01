package com.example.barberia_app.remote

import com.example.barberia_app.remote.model.BarberoDto
import com.example.barberia_app.remote.model.ListaEsperaDto
import com.example.barberia_app.remote.model.PromocionDto
import com.example.barberia_app.remote.model.ServicioDto
import com.example.barberia_app.remote.model.TurnoDto
import com.example.barberia_app.remote.model.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.DELETE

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

    @POST("lista-espera")
    suspend fun unirseListaEspera(@Body solicitud: ListaEsperaDto): ListaEsperaDto

    @GET("lista-espera/usuario/{email}")
    suspend fun obtenerListaEsperaUsuario(@Path("email") email: String): List<ListaEsperaDto>

    @PUT("lista-espera/{id}/confirmar")
    suspend fun confirmarCupoListaEspera(@Path("id") id: Long): ListaEsperaDto

    @DELETE("lista-espera/{id}")
    suspend fun eliminarListaEspera(@Path("id") id: Long)

    @PUT("lista-espera/{id}/confirmar")
    suspend fun confirmarCupoListaEspera(
        @Path("id") id: Long,
        @Query("usuarioId") usuarioId: Int
    ): ListaEsperaDto

    // Promociones
    @GET("promociones/activa")
    suspend fun getPromocionActiva(): retrofit2.Response<PromocionDto>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body usuario: UsuarioDto
    ): UsuarioDto
}