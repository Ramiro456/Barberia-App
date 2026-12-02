package com.example.barberia_app.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberia_app.components.Carrito
import com.example.barberia_app.components.home.Categorias
import com.example.barberia_app.components.home.PromoBanner
import com.example.barberia_app.components.home.TarjetaServicio
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.remote.model.PromocionDto
import com.example.barberia_app.ui.theme.backgroundDark
import com.example.barberia_app.ui.theme.goldPrimary
import com.example.barberia_app.ui.theme.surfaseCard
import com.example.barberia_app.ui.theme.textMuted
import com.example.barberia_app.ui.theme.textWhite
import com.example.barberia_app.viewmodels.HomeViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.barberia_app.components.home.NotificacionesBottomSheet

data class ServicioModel(
    val id: String,
    val titulo: String,
    val detalles: String,
    val precio: String,
    val categoria: String
)

/**
 * Pantalla principal del catálogo de la barbería.
 *
 * Esta vista permite a los usuarios explorar servicios, aplicar promociones vigentes y gestionar
 * una selección de servicios (carrito) para la reserva de turnos.
 *
 * Gestiona el estado a través de [HomeViewModel], el cual provee la lista de servicios filtrados,
 * las promociones activas y el sistema de notificaciones del usuario.
 */
@Composable
fun Home_Catalogo(
    nombreUsuario: String = SesionManager.usuarioActual?.nombre ?: "Invitado",
    viewModel: HomeViewModel = viewModel(),
    onNotificationClick: () -> Unit = {},
    onNavigateToTurnos: (List<ServicioModel>, Int, PromocionDto?) -> Unit = { _, _, _ -> },
    onIrAMisTurnos: () -> Unit = {}
) {
    val saludoTexto = if (nombreUsuario.isNotBlank()) "¡Hola, $nombreUsuario" else "¡Hola!"

    // Launcher para solicitar permisos de notificaciones en Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    // Control del estado de visibilidad del panel de notificaciones
    var mostrarNotificaciones by remember { mutableStateOf(false) }

    // Carga inicial de datos y solicitud de permisos
    LaunchedEffect(Unit) {
        viewModel.cargarPromocionActiva()
        viewModel.cargarNotificacionesUsuario()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            // Encabezado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(surfaseCard),
                        contentAlignment = Alignment.Center
                    ) {
                        // Aca deberia ir la foto de perfil del usuario
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil del usuario",
                            tint = textMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = saludoTexto,
                            color = textWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "¿Qué servicios buscas hoy?",
                            color = textMuted,
                            fontSize = 13.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(surfaseCard)
                        .clickable {
                            // Carga notificaciones al abrir el panel
                            viewModel.cargarNotificacionesUsuario()
                            mostrarNotificaciones = true
                            // Navegación o acción externa de notificaciones
                            onNotificationClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notificaciones",
                        tint = goldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    if (viewModel.cantidadSinLeer > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF5350))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            viewModel.promoVigente?.let { promo ->
                PromoBanner(
                    tituloPromo = promo.titulo,
                    descuento = promo.descuentoTexto,
                    validez = promo.validezTexto,
                    porcentaje = promo.porcentajeDescuento,
                    promoAplicada = viewModel.promoAplicada,
                    onAplicarPromoClick = { viewModel.aplicarOQuitarPromo() }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            Categorias(
                categoriaSeleccionada = viewModel.categoriaSeleccionada,
                onCategoriaSelected = { viewModel.onCategoriaSelected(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(viewModel.serviciosFiltrados, key = { it.id }) { servicio ->
                    val estaSeleccionado = viewModel.serviciosSeleccionadosIds.contains(servicio.id)

                    TarjetaServicio(
                        servicio = servicio,
                        isSelected = estaSeleccionado,
                        onAddClick = {
                            viewModel.toggleSeleccionServicio(servicio.id)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(if (viewModel.servicioSeleccionados.isNotEmpty()) 260.dp else 90.dp))
                }
            }
        }

        if (viewModel.servicioSeleccionados.isNotEmpty()) {
            Carrito(
                serviciosSeleccionados = viewModel.servicioSeleccionados,
                totalMonto = viewModel.totalMonto,
                onContinuarClick = {
                    // Navegación hacia la pantalla de turnos con los datos del carrito
                    onNavigateToTurnos(
                        viewModel.servicioSeleccionados,
                        viewModel.subtotalSinDescuento,
                        if (viewModel.promoAplicada) viewModel.promoVigente else null
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp)
            )
        }

        if (mostrarNotificaciones) {
            NotificacionesBottomSheet(
                notificaciones = viewModel.notificaciones,
                onDismiss = {
                    // Cierra el panel y marca mensajes como leídos
                    viewModel.marcarTodasComoLeidas()
                    mostrarNotificaciones = false
                },
                onMarcarLeidasClick = { viewModel.marcarTodasComoLeidas() },
                onNotificacionClick = {
                    viewModel.marcarTodasComoLeidas()
                    // Navegación a la sección de mis turnos desde la notificación
                    mostrarNotificaciones = false
                    onIrAMisTurnos()
                }
            )
        }
    }
}