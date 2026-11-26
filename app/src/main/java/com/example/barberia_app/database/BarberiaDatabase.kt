package com.example.barberia_app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.barberia_app.database.DAO.BarberoDao
import com.example.barberia_app.database.DAO.ServicioDao
import com.example.barberia_app.database.DAO.TurnoDao
import com.example.barberia_app.database.DAO.UsuarioDao
import com.example.barberia_app.database.Entidades.Barbero
import com.example.barberia_app.database.Entidades.Servicio
import com.example.barberia_app.database.Entidades.Turno
import com.example.barberia_app.database.Entidades.Usuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Usuario::class, Barbero::class, Servicio::class, Turno::class],
    version = 1,
    exportSchema = false
)
abstract class BarberiaDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun barberoDao(): BarberoDao
    abstract fun servicioDao(): ServicioDao
    abstract fun turnoDao(): TurnoDao

    companion object {
        @Volatile
        private var INSTANCE: BarberiaDatabase? = null

        fun getInstance(context: Context): BarberiaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BarberiaDatabase::class.java,
                    "barberia_database"
                )
                    .addCallback(buildDatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private fun buildDatabaseCallback(): Callback {
            return object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    INSTANCE?.let { database ->
                        CoroutineScope(Dispatchers.IO).launch {
                            // Precarga de barberos
                            database.barberoDao().insert(
                                Barbero(nombre = "Marcos", rol = "Master Barber", inicial = "M"),
                                Barbero(nombre = "Lucas", rol = "Estilista", inicial = "L")
                            )

                            //Precarga de servicios
                            database.servicioDao().insert(
                                Servicio(titulo = "Corte Fade / Degradé", detalles = "45 min • Tijera y máquina", precio = 10000, categoria = "Cortes"),
                                Servicio(titulo = "Corte Clásico", detalles = "30 min • Tijera", precio = 8500, categoria = "Cortes"),
                                Servicio(titulo = "Perfilado de Barba", detalles = "30 min • Toalla caliente y navaja", precio = 6000, categoria = "Barba"),
                                Servicio(titulo = "Corte + Barba Completo", detalles = "75 min • Servicio integral", precio = 14500, categoria = "Combos")
                            )
                        }
                    }
                }
            }
        }
    }
}