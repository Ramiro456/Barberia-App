package com.example.barberia_app.database.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.barberia_app.database.Entidades.Servicio

@Dao
interface ServicioDao {
    @Query("SELECT * FROM servicios")
    suspend fun getAll(): List<Servicio>

    @Query("SELECT * FROM servicios WHERE categoria = :categoria")
    suspend fun getByCategoria(categoria: String): List<Servicio>

    @Insert
    suspend fun insert(vararg servicio: Servicio)

    @Update
    suspend fun update(servicio: Servicio)

    @Delete
    suspend fun delete(servicio: Servicio)
}