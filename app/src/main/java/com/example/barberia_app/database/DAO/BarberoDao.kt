package com.example.barberia_app.database.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.barberia_app.database.Entidades.Barbero

@Dao
interface BarberoDao {
    @Query("SELECT * FROM barberos")
    suspend fun getAll(): List<Barbero>

    @Insert
    suspend fun insert(vararg barbero: Barbero)

    @Update
    suspend fun update(barbero: Barbero)

    @Delete
    suspend fun delete(barbero: Barbero)
}