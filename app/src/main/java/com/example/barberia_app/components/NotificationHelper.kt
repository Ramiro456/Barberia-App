package com.example.barberia_app.components

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.barberia_app.R

object NotificationHelper {
    private const val CHANNEL_ID = "canal_lista_espera"
    private const val CHANNEL_NAME = "Lista de Espera"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos cuando se libera un turno en la barbería"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun mostrarTurnoLiberado(
        context: Context,
        idNotificacion: Int,
        servicios: String,
        profesional: String,
        fecha: String,
        hora: String
    ) {
        crearCanal(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val tienePermiso = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!tienePermiso) return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("¡Se liberó un turno en la barbería!")
            .setContentText("$servicios con $profesional · $fecha a las $hora")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Se liberó un lugar para $servicios con $profesional el $fecha a las $hora. Entrá a la app para confirmarlo.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(idNotificacion, notification)
    }
}