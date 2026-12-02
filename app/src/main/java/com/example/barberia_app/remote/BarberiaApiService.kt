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

/**
 * Interfaz que define los endpoints de la API para el sistema de la barbería.
 * Proporciona métodos para la gestión de usuarios, servicios, barberos, turnos y promociones.
 */
interface BarberiaApiService {

    // --- Usuarios ---

    /**
     * Obtiene la lista completa de usuarios registrados.
     * @return Una lista de objetos [UsuarioDto].
     */
    @GET("users")
    suspend fun getUsers(): List<UsuarioDto>

    /**
     * Registra un nuevo usuario en el sistema.
     * @param usuario Objeto [UsuarioDto] con la información del registro.
     * @return El objeto [UsuarioDto] creado.
     */
    @POST("users")
    suspend fun registerUser(@Body usuario: UsuarioDto): UsuarioDto

    /**
     * Realiza el proceso de autenticación de un usuario.
     * @param email Correo electrónico del usuario.
     * @param password Contraseña del usuario.
     * @return El objeto [UsuarioDto] si las credenciales son válidas.
     */
    @GET("users/login")
    suspend fun login(
        @Query("email") email: String,
        @Query("password") password: String
    ): UsuarioDto

    /**
     * Envía una solicitud de recuperación de contraseña.
     * @param body Mapa que contiene el correo electrónico para la recuperación.
     * @return Verdadero si la solicitud fue procesada con éxito.
     */
    @POST("users/recover")
    suspend fun recoverPassword(@Body body: Map<String, String>): Boolean

    // --- Servicios ---

    /**
     * Obtiene el catálogo de servicios ofrecidos por la barbería.
     * @return Lista de objetos [ServicioDto].
     */
    @GET("servicios")
    suspend fun getServicios(): List<ServicioDto>

    // --- Barberos ---

    /**
     * Obtiene la lista de barberos disponibles en el local.
     * @return Lista de objetos [BarberoDto].
     */
    @GET("barberos")
    suspend fun getBarberos(): List<BarberoDto>

    // --- Turnos ---

    /**
     * Recupera todos los turnos asociados a un usuario específico.
     * @param usuarioId Identificador único del usuario.
     * @return Lista de turnos [TurnoDto] del usuario.
     */
    @GET("turnos/usuario/{usuarioId}")
    suspend fun getTurnosByUsuario(@Path("usuarioId") usuarioId: Int): List<TurnoDto>

    /**
     * Consulta los turnos que ya están reservados para una fecha y barbero específico.
     * @param fecha Fecha a consultar en formato cadena.
     * @param barberoId Identificador opcional del barbero para filtrar.
     * @return Lista de turnos [TurnoDto] ocupados.
     */
    @GET("turnos/ocupados")
    suspend fun getTurnosOcupados(
        @Query("fecha") fecha: String,
        @Query("barberoId") barberoId: Int? = null
    ): List<TurnoDto>

    /**
     * Crea una nueva reserva de turno.
     * @param turno Objeto [TurnoDto] con los detalles de la reserva.
     * @return El objeto [TurnoDto] confirmado por el servidor.
     */
    @POST("turnos")
    suspend fun crearTurno(@Body turno: TurnoDto): TurnoDto

    /**
     * Cancela un turno existente mediante su identificador.
     * @param id Identificador del turno a cancelar.
     * @return El objeto [TurnoDto] actualizado con el estado de cancelación.
     */
    @PUT("turnos/{id}/cancelar")
    suspend fun cancelarTurno(@Path("id") id: Int): TurnoDto

    /**
     * Agrega a un usuario a la lista de espera para una fecha u horario determinado.
     * @param solicitud Datos de la entrada en lista de espera [ListaEsperaDto].
     * @return El objeto [ListaEsperaDto] creado.
     */
    @POST("lista-espera")
    suspend fun unirseListaEspera(@Body solicitud: ListaEsperaDto): ListaEsperaDto

    /**
     * Obtiene los registros de la lista de espera para un usuario mediante su correo.
     * @param email Correo electrónico del usuario.
     * @return Lista de entradas en la lista de espera [ListaEsperaDto].
     */
    @GET("lista-espera/usuario/{email}")
    suspend fun obtenerListaEsperaUsuario(@Path("email") email: String): List<ListaEsperaDto>

    /**
     * Confirma la asignación de un cupo que se liberó en la lista de espera.
     * @param id Identificador del registro en la lista de espera.
     * @return Objeto [ListaEsperaDto] actualizado.
     */
    @PUT("lista-espera/{id}/confirmar")
    suspend fun confirmarCupoListaEspera(@Path("id") id: Long): ListaEsperaDto

    /**
     * Elimina a un usuario de la lista de espera.
     * @param id Identificador único del registro a eliminar.
     */
    @DELETE("lista-espera/{id}")
    suspend fun eliminarListaEspera(@Path("id") id: Long)

    /**
     * Confirma un cupo de lista de espera vinculándolo a un ID de usuario específico.
     * // Se utiliza cuando un cupo queda disponible y el usuario acepta la notificación
     * @param id Identificador de la lista de espera.
     * @param usuarioId Identificador del usuario que confirma.
     * @return El objeto [ListaEsperaDto] con el cupo confirmado.
     */
    @PUT("lista-espera/{id}/confirmar")
    suspend fun confirmarCupoListaEspera(
        @Path("id") id: Long,
        @Query("usuarioId") usuarioId: Int
    ): ListaEsperaDto

    // Promociones

    /**
     * Obtiene la promoción que se encuentra vigente actualmente.
     * @return Una respuesta [retrofit2.Response] que contiene el [PromocionDto].
     */
    @GET("promociones/activa")
    suspend fun getPromocionActiva(): retrofit2.Response<PromocionDto>

    /**
     * Actualiza la información de perfil de un usuario existente.
     * @param id Identificador del usuario a modificar.
     * @param usuario Objeto [UsuarioDto] con los nuevos datos.
     * @return El objeto [UsuarioDto] actualizado.
     */
    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body usuario: UsuarioDto
    ): UsuarioDto
}