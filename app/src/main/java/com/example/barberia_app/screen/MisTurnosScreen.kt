package com.example.barberia_app.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberia_app.remote.model.ListaEsperaDto
import com.example.barberia_app.remote.model.TurnoDto
import com.example.barberia_app.ui.theme.backgroundDark
import com.example.barberia_app.ui.theme.borderSubtle
import com.example.barberia_app.ui.theme.goldPrimary
import com.example.barberia_app.ui.theme.surfaseCard
import com.example.barberia_app.ui.theme.textDark
import com.example.barberia_app.ui.theme.textMuted
import com.example.barberia_app.ui.theme.textWhite
import com.example.barberia_app.viewmodels.MisTurnosViewModel

/**
 * Pantalla principal de gestión de turnos del usuario.
 *
 * Permite visualizar turnos confirmados, gestionar inscripciones en la lista de espera,
 * confirmar cupos liberados y revisar el historial de servicios.
 *
 * @param viewModel Instancia de [MisTurnosViewModel] que centraliza el estado de los turnos,
 * lista de espera y la lógica de cancelación/confirmación.
 * @param onNuevoTurnoClick Callback para navegar a la pantalla de reserva de nuevos turnos.
 */
@Composable
fun MisTurnosScreen(
    viewModel: MisTurnosViewModel = viewModel(),
    onNuevoTurnoClick: () -> Unit = {}
) {
    LaunchedEffect(Unit) { // Carga inicial de datos al entrar a la pantalla
        viewModel.cargarDatos()
    }

    if (viewModel.mensajeFeedback != null) { // Muestra diálogos de error o éxito según el estado del ViewModel
        AlertDialog(
            onDismissRequest = { viewModel.limpiarMensaje() },
            containerColor = surfaseCard,
            title = {
                Text(
                    text = "Aviso",
                    color = goldPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = viewModel.mensajeFeedback ?: "",
                    color = textWhite,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.limpiarMensaje() }) {
                    Text("ACEPTAR", color = goldPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDark)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Encabezado + botón rápido para sacar turno
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Mis Turnos",
                    color = textWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Gestioná tus reservas y lista de espera",
                    color = textMuted,
                    fontSize = 13.sp
                )
            }

            Button(
                onClick = onNuevoTurnoClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = goldPrimary,
                    contentColor = textDark
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reservar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Selector de pestañas (Tabs)
        val cantidadProximos = viewModel.turnosConfirmados.size + viewModel.turnosLiberados.size
        val cantidadEspera = viewModel.listaEsperaActiva.size
        val tabs = listOf(
            "Próximos ($cantidadProximos)",
            "En espera ($cantidadEspera)",
            "Historial"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(surfaseCard)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { index, titulo ->
                val activo = viewModel.tabSeleccionada == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (activo) goldPrimary else Color.Transparent)
                        .clickable { viewModel.seleccionarTab(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = titulo,
                        color = if (activo) textDark else textMuted,
                        fontSize = 12.sp,
                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = goldPrimary)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 110.dp)
            ) {
                when (viewModel.tabSeleccionada) { // Filtrado de contenido según la pestaña activa
                    0 -> { // PRÓXIMOS (Cupos liberados arriba + Turnos confirmados)
                        if (viewModel.turnosLiberados.isEmpty() && viewModel.turnosConfirmados.isEmpty()) {
                            item {
                                MensajeVacio("No tenés turnos próximos agendados.")
                            }
                        }

                        items(viewModel.turnosLiberados) { liberado ->
                            TarjetaCupoLiberado(
                                item = liberado,
                                onConfirmar = { liberado.id?.let { viewModel.confirmarCupoLiberado(it) } },
                                onDescartar = { liberado.id?.let { viewModel.salirDeListaEspera(it) } }
                            )
                        }

                        items(viewModel.turnosConfirmados) { turno ->
                            val nombreBarbero = turno.barberoId?.let { viewModel.mapaBarberos[it] } ?: "Cualquiera"
                            TarjetaTurnoConfirmado(
                                turno = turno,
                                nombreBarbero = nombreBarbero,
                                esHistorial = false,
                                onCancelar = { turno.id?.let { viewModel.cancelarTurno(it) } }
                            )
                        }
                    }

                    1 -> { // EN LISTA DE ESPERA
                        if (viewModel.listaEsperaActiva.isEmpty()) {
                            item {
                                MensajeVacio("No estás anotado en ninguna lista de espera.")
                            }
                        }

                        items(viewModel.listaEsperaActiva) { espera ->
                            TarjetaListaEspera(
                                item = espera,
                                onSalir = { espera.id?.let { viewModel.salirDeListaEspera(it) } }
                            )
                        }
                    }

                    2 -> { // HISTORIAL
                        if (viewModel.turnosHistorial.isEmpty()) {
                            item {
                                MensajeVacio("Todavía no tenés historial de turnos.")
                            }
                        }

                        items(viewModel.turnosHistorial) { turno ->
                            val nombreBarbero = turno.barberoId?.let { viewModel.mapaBarberos[it] } ?: "Cualquiera"
                            TarjetaTurnoConfirmado(
                                turno = turno,
                                nombreBarbero = nombreBarbero,
                                esHistorial = true,
                                onCancelar = {}
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaCupoLiberado(
    item: ListaEsperaDto,
    onConfirmar: () -> Unit,
    onDescartar: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1C1912),
        border = BorderStroke(1.5.dp, goldPrimary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(goldPrimary.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "⚡ ¡CUPO LIBERADO!",
                        color = goldPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "$${item.montoTotal.toInt()}",
                    color = goldPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.servicios,
                color = textWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Profesional: ${item.profesional}",
                color = textMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${item.fechaPreferida} · ${item.horaLiberada ?: "Horario disponible"} hs",
                color = goldPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onConfirmar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = goldPrimary,
                        contentColor = textDark
                    ),
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Text("CONFIRMAR TURNO", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDescartar,
                    border = BorderStroke(1.dp, borderSubtle),
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier.height(42.dp)
                ) {
                    Text("Descartar", color = textMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun TarjetaTurnoConfirmado(
    turno: TurnoDto,
    nombreBarbero: String,
    esHistorial: Boolean,
    onCancelar: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = surfaseCard,
        border = BorderStroke(1.dp, borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val badgeBg = if (esHistorial) Color(0xFF2C2C2C) else Color(0xFF2E7D32).copy(alpha = 0.25f)
                val badgeText = if (esHistorial) textMuted else Color(0xFF66BB6A)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = turno.estado.uppercase(),
                        color = badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "$${turno.montoTotal}",
                    color = goldPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = turno.servicioDescripcion,
                color = textWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Profesional: $nombreBarbero",
                color = textMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${turno.fecha} · ${turno.hora} hs",
                color = textWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (!esHistorial) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onCancelar,
                    border = BorderStroke(1.dp, Color(0xFF5C2626)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF241818)
                    ),
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Text(
                        text = "CANCELAR TURNO",
                        color = Color(0xFFEF5350),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaListaEspera(
    item: ListaEsperaDto,
    onSalir: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = surfaseCard,
        border = BorderStroke(1.dp, borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(goldPrimary.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "⏳ EN LISTA DE ESPERA",
                        color = goldPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "$${item.montoTotal.toInt()}",
                    color = textMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.servicios,
                color = textWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Profesional: ${item.profesional}",
                color = textMuted,
                fontSize = 12.sp
            )
            Text(
                text = "${item.fechaPreferida} · ${item.franjaHoraria}",
                color = Color(0xFFCCCCCC),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Salir de la lista de espera",
                color = textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onSalir() }
            )
        }
    }
}

@Composable
private fun MensajeVacio(texto: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = textMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}