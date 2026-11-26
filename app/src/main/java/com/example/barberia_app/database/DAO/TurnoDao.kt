package com.example.barberia_app.database.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.barberia_app.database.Entidades.Turno

@Dao
interface TurnoDao {
    @Query("SELECT * FROM turnos")
    suspend fun getAll(): List<Turno>

    @Query("SELECT * FROM turnos WHERE usuario_id = :usuarioId ORDER BY idTurnos DESC")
    suspend fun getTurnosByUsuario(usuarioId: Int): List<Turno>

    @Query("SELECT hora FROM turnos WHERE fecha = :fecha AND barbero_id = :barberoId AND estado = 'Confirmado'")
    suspend fun getHorasOcupadas(fecha: String, barberoId: Int): List<String>

    @Insert
    suspend fun insert(vararg turno: Turno)

    @Update
    suspend fun update(turno: Turno)

    @Delete
    suspend fun delete(turno: Turno)
}