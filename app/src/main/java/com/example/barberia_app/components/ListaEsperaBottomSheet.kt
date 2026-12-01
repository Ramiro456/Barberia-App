package com.example.barberia_app.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.barberia_app.ui.theme.backgroundDark
import com.example.barberia_app.ui.theme.goldPrimary
import com.example.barberia_app.ui.theme.surfaseCard
import com.example.barberia_app.ui.theme.textMuted
import com.example.barberia_app.ui.theme.textWhite

data class DiaEsperaUi(
    val id: String,
    val diaNombre: String,
    val numero: String,
    val mesAnio: String,
    val fechaCompleta: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaEsperaBottomSheet(
    serviciosSeleccionados: String,
    totalPrecio: Int,
    profesionalSeleccionado: String,
    diasDisponibles: List<DiaEsperaUi>,
    diaInicial: DiaEsperaUi,
    hayHorariosLibresHoy: Boolean,
    onDismiss: () -> Unit,
    onReservarAhoraClick: () -> Unit,
    onConfirmarListaEspera: (fecha: String, franjas: List<String>) -> Unit
) {
    val opcionesFranja = listOf(
        "En cualquier momento",
        "Mañana (09:30 - 13:00)",
        "Tarde (16:00 - 20:30)"
    )
    var diaElegido by remember { mutableStateOf(diaInicial) }
    var franjasSeleccionadas by remember { mutableStateOf(listOf("En cualquier momento")) }

    val fechaFormateada = "${diaElegido.diaNombre} ${diaElegido.numero} (${diaElegido.mesAnio})"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = surfaseCard,
        contentColor = textWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Únete a la lista de espera",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Seleccioná la fecha y franja horaria que mejor te queden. Te avisaremos apenas se libere un lugar.",
                fontSize = 13.sp,
                color = textMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Resumen de servicios, profesional y monto
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = backgroundDark,
                border = BorderStroke(1.dp, Color(0xFF2C2C2C)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = serviciosSeleccionados.ifBlank { "Sin servicios seleccionados" },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = textWhite
                        )
                        Text(
                            text = "Profesional: $profesionalSeleccionado",
                            fontSize = 12.sp,
                            color = textMuted
                        )
                    }
                    Text(
                        text = "$$totalPrecio",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = goldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de Fecha dentro del BottomSheet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fecha preferida",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textWhite
                )
                Text(
                    text = diaElegido.mesAnio,
                    fontSize = 12.sp,
                    color = textMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(diasDisponibles) { dia ->
                    val esSeleccionado = dia.id == diaElegido.id
                    Box(
                        modifier = Modifier
                            .size(width = 50.dp, height = 60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (esSeleccionado) goldPrimary else backgroundDark)
                            .clickable { diaElegido = dia },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = dia.diaNombre,
                                color = if (esSeleccionado) backgroundDark else textMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dia.numero,
                                color = if (esSeleccionado) backgroundDark else textWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de Franja Horaria
            Text(
                text = "Preferencia horaria",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = textWhite
            )
            Spacer(modifier = Modifier.height(8.dp))

            opcionesFranja.forEach { opcion ->
                val seleccionada = franjasSeleccionadas.contains(opcion)
                Surface(
                    onClick = {
                        franjasSeleccionadas = if (opcion == "En cualquier momento") {
                            listOf("En cualquier momento")
                        } else {
                            val sinCualquier = franjasSeleccionadas - "En cualquier momento"
                            if (seleccionada && sinCualquier.size > 1) {
                                sinCualquier - opcion
                            } else {
                                (sinCualquier + opcion).distinct()
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (seleccionada) goldPrimary.copy(alpha = 0.15f) else backgroundDark,
                    border = BorderStroke(
                        1.dp,
                        if (seleccionada) goldPrimary else Color(0xFF333333)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opcion,
                            color = if (seleccionada) goldPrimary else textWhite,
                            fontSize = 13.sp,
                            fontWeight = if (seleccionada) FontWeight.SemiBold else FontWeight.Normal
                        )
                        if (seleccionada) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = goldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Aviso estilo Fresha si todavía quedan horarios libres en el día original
            if (hayHorariosLibresHoy && diaElegido.id == diaInicial.id) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = goldPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, goldPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hay horarios libres ese día.",
                            fontSize = 12.sp,
                            color = textWhite,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onReservarAhoraClick,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Reservar ahora →",
                                color = goldPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onConfirmarListaEspera(diaElegido.fechaCompleta, franjasSeleccionadas)
                    onDismiss()
                },
                enabled = serviciosSeleccionados.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = goldPrimary,
                    contentColor = backgroundDark,
                    disabledContainerColor = backgroundDark,
                    disabledContentColor = textMuted
                )
            ) {
                Text(
                    text = if (serviciosSeleccionados.isBlank())
                        "SELECCIONÁ UN SERVICIO EN INICIO"
                    else
                        "UNIRME A LA LISTA DE ESPERA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}