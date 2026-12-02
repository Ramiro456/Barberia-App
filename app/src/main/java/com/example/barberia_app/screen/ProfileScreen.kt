package com.example.barberia_app.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberia_app.components.ProfileMenuItem
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.ui.theme.backgroundDark
import com.example.barberia_app.ui.theme.goldPrimary
import com.example.barberia_app.ui.theme.surfaseCard
import com.example.barberia_app.ui.theme.textMuted
import com.example.barberia_app.ui.theme.textWhite
import com.example.barberia_app.viewmodels.ProfileViewModel

/**
 * Pantalla de perfil de usuario que permite visualizar y editar la información personal,
 * gestionar preferencias de notificaciones y acceder a opciones legales y de soporte.
 *
 * @param viewModel Instancia de [ProfileViewModel] que gestiona el estado del perfil,
 * la carga de datos del usuario y las operaciones de actualización y cierre de sesión.
 * @param onDatosPersonalesClick Callback ejecutado al interactuar con la sección de datos.
 * @param onMetodosPagoClick Navegación a la gestión de pagos.
 * @param onAyudaClick Navegación al centro de soporte.
 * @param onTerminosClick Navegación a los términos legales.
 * @param onLogoutClick Callback para redirigir al usuario tras cerrar la sesión con éxito.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = viewModel(),
    onDatosPersonalesClick: () -> Unit = {},
    onMetodosPagoClick: () -> Unit = {},
    onAyudaClick: () -> Unit = {},
    onTerminosClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    // Controla la visibilidad del modal para editar información del usuario
    var mostrarModalDatos by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Carga inicial de la información del usuario desde la base de datos o sesión
        viewModel.cargarDatosPerfil()
    }

    // Lógica para determinar el estilo visual según la categoría del cliente (ej. VIP o regular)
    val colorBadgeFondo = if (viewModel.esClienteFrecuente) Color(0xFF2B2414) else Color(0xFF222222)
    val colorBadgeBorde = if (viewModel.esClienteFrecuente) Color(0xFF4A3B18) else Color(0xFF383838)
    val colorBadgeTexto = if (viewModel.esClienteFrecuente) goldPrimary else textMuted

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(50.dp))

        Text(
            text = "Mi Perfil",
            color = textWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tarjeta de Datos del Usuario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = surfaseCard)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(2.dp, goldPrimary), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = viewModel.inicialUsuario,
                        color = goldPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = viewModel.nombreUsuario,
                        color = textWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = viewModel.telefono,
                        color = textMuted,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colorBadgeFondo,
                        border = BorderStroke(1.dp, colorBadgeBorde)
                    ) {
                        Text(
                            text = viewModel.etiquetaCategoriaCliente,
                            color = colorBadgeTexto,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tarjeta de Opciones de Cuenta
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = surfaseCard)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileMenuItem(
                    icon = Icons.Default.Person,
                    titulo = "Datos personales",
                    onClick = {
                        // Prepara el estado del ViewModel y muestra el formulario de edición
                        viewModel.limpiarMensaje()
                        mostrarModalDatos = true
                        onDatosPersonalesClick()
                    }
                )

                HorizontalDivider(
                    color = Color(0xFF2A2A2A),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF262626)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = "Recordatorios por WhatsApp",
                        color = textWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = viewModel.recordatoriosWhatsApp,
                        // Actualiza la preferencia del usuario en el ViewModel
                        onCheckedChange = { viewModel.toggleRecordatorios(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = backgroundDark,
                            checkedTrackColor = goldPrimary,
                            uncheckedThumbColor = textMuted,
                            uncheckedTrackColor = Color(0xFF2A2A2A)
                        )
                    )
                }

                HorizontalDivider(
                    color = Color(0xFF2A2A2A),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                ProfileMenuItem(
                    icon = Icons.Default.CreditCard,
                    titulo = "Métodos de pago preferidos",
                    onClick = onMetodosPagoClick
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tarjeta de Soporte y Legales
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = surfaseCard)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileMenuItem(
                    icon = Icons.Default.HelpOutline,
                    titulo = "Centro de ayuda y soporte",
                    onClick = onAyudaClick
                )

                HorizontalDivider(
                    color = Color(0xFF2A2A2A),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                ProfileMenuItem(
                    icon = Icons.Default.Description,
                    titulo = "Términos y condiciones",
                    onClick = onTerminosClick
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            // Ejecuta el proceso de limpieza de sesión y navegación de salida
            onClick = { viewModel.cerrarSesion(onLogoutClick) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2D1B1B),
                contentColor = Color(0xFFE57373)
            )
        ) {
            Text(
                text = "Cerrar Sesión",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(100.dp))
    }

    if (mostrarModalDatos) {
        // Obtención de los datos actuales de la sesión para pre-rellenar el formulario
        val usuario = SesionManager.usuarioActual
        var nombre by remember { mutableStateOf(usuario?.nombre ?: "") }
        var apellido by remember { mutableStateOf(usuario?.apellido ?: "") }
        var email by remember { mutableStateOf(usuario?.email ?: "") }
        var telefonoEdit by remember { mutableStateOf(usuario?.telefono ?: "") }
        // Estado local para la gestión de cambio de contraseña
        var nuevaPassword by remember { mutableStateOf("") }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = goldPrimary,
            unfocusedBorderColor = Color(0xFF333333),
            focusedTextColor = textWhite,
            unfocusedTextColor = textWhite,
            focusedLabelColor = goldPrimary,
            unfocusedLabelColor = textMuted
        )

        ModalBottomSheet(
            onDismissRequest = { mostrarModalDatos = false },
            containerColor = backgroundDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Datos personales",
                    color = textWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = apellido,
                    onValueChange = { apellido = it },
                    label = { Text("Apellido") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = telefonoEdit,
                    onValueChange = { telefonoEdit = it },
                    label = { Text("Teléfono") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nuevaPassword,
                    onValueChange = { nuevaPassword = it },
                    label = { Text("Nueva contraseña (opcional)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                viewModel.mensajePerfil?.let { error ->
                    // Muestra errores de validación o respuesta del servidor
                    Text(
                        text = error,
                        color = Color(0xFFEF5350),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        // Envía los nuevos datos al ViewModel para su procesamiento y persistencia
                        viewModel.actualizarDatosPersonales(
                            nuevoNombre = nombre,
                            nuevoApellido = apellido,
                            nuevoEmail = email,
                            nuevoTelefono = telefonoEdit,
                            nuevaPassword = nuevaPassword,
                            onSuccess = { mostrarModalDatos = false }
                        )
                    },
                    // Deshabilita el botón mientras se realiza la operación asíncrona
                    enabled = !viewModel.guardandoDatos,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = goldPrimary,
                        contentColor = backgroundDark
                    )
                ) {
                    Text(
                        text = if (viewModel.guardandoDatos) "Guardando..." else "Guardar cambios",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}