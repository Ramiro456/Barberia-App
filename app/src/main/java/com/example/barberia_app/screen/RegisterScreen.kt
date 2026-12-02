package com.example.barberia_app.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberia_app.components.BarberButton
import com.example.barberia_app.ui.theme.backgroundDark
import com.example.barberia_app.ui.theme.borderSubtle
import com.example.barberia_app.ui.theme.goldPrimary
import com.example.barberia_app.ui.theme.surfaseCard
import com.example.barberia_app.ui.theme.textMuted
import com.example.barberia_app.ui.theme.textWhite
import com.example.barberia_app.viewmodels.RegisterViewModel

/**
 * Pantalla de registro de la aplicación.
 *
 * Permite a los nuevos usuarios crear una cuenta proporcionando sus datos personales.
 * Gestiona el estado de los campos de entrada, las validaciones y la lógica de registro
 * a través de [RegisterViewModel].
 *
 * @param onRegisterSuccess Acción a ejecutar tras un registro exitoso.
 * @param onLoginClick Acción para navegar a la pantalla de inicio de sesión.
 * @param onGoogleSignInClick Acción para iniciar el proceso de autenticación con Google.
 * @param viewModel Instancia encargada de la lógica de negocio y validación del registro.
 */
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDark)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Permite el desplazamiento si el contenido excede el alto de la pantalla
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "CREAR CUENTA",
                color = textWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Completa tus datos para registrarte",
                color = textMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 6.dp, bottom = 28.dp)
            )

            OutlinedTextField(
                // Vinculación bidireccional con el estado del ViewModel
                value = viewModel.nombre,
                onValueChange = { viewModel.onNombreChange(it) },
                label = { Text("Nombre") },
                placeholder = { Text("Aldo") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Icono Usuario",
                        tint = textMuted
                    )
                },
                // Estado de error basado en la validación del ViewModel
                isError = viewModel.nombreError != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = outlinedFieldColors()
            )
            // Muestra mensaje de error si existe validación fallida en el ViewModel
            CampoErrorText(viewModel.nombreError)

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = viewModel.apellido,
                onValueChange = { viewModel.onApellidoChange(it) },
                label = { Text("Apellido") },
                placeholder = { Text("Roldan") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Icono Usuario",
                        tint = textMuted
                    )
                },
                isError = viewModel.apellidoError != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = outlinedFieldColors()
            )
            CampoErrorText(viewModel.apellidoError)

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = viewModel.email,
                onValueChange = { viewModel.onEmailChange(it) },
                label = { Text("Corre electrónico") },
                placeholder = { Text("ejemplo@correo.com") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Icono Email",
                        tint = textMuted
                    )
                },
                isError = viewModel.emailError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = outlinedFieldColors()
            )
            CampoErrorText(viewModel.emailError)

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = viewModel.telefono,
                // Actualiza el estado del teléfono y valida el formato numérico
                onValueChange = { viewModel.onTelefonoChange(it) },
                label = { Text("Número de Teléfono") },
                placeholder = { Text("+54 385 1234567") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Icono Teléfono",
                        tint = textMuted
                    )
                },
                isError = viewModel.telefonoError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = outlinedFieldColors()
            )
            CampoErrorText(viewModel.telefonoError)

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = viewModel.password,
                onValueChange = { viewModel.onPasswordChange(it) },
                label = { Text("Contraseña") },
                placeholder = { Text("••••••••••••••••") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Password,
                        contentDescription = "Icono Password",
                        tint = textMuted
                    )
                },
                trailingIcon = {
                    // Control de alternancia de visibilidad de la contraseña
                    val icon = if (viewModel.isPasswordVisibility) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(onClick = { viewModel.togglePasswordVisibility() }) {
                        Icon(imageVector = icon, contentDescription = "Alternar Visibilidad", tint = textMuted)
                    }
                },
                isError = viewModel.passwordError != null,
                singleLine = true,
                // Transforma el texto según el estado de visibilidad
                visualTransformation = if (viewModel.isPasswordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = outlinedFieldColors()
            )
            CampoErrorText(viewModel.passwordError)

            Spacer(modifier = Modifier.height(24.dp))

            BarberButton(
                text = "REGISTRARME",
                // Ejecuta la lógica de registro y navegación en caso de éxito
                onClick = { viewModel.register(onSuccess = onRegisterSuccess) },
                enabled = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = borderSubtle)
                Text(
                    text = " o continuar con ",
                    color = textMuted,
                    fontSize = 12.sp
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = borderSubtle)
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onGoogleSignInClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = surfaseCard
                ),
                border = BorderStroke(1.dp, borderSubtle)
            ){
                Text(
                    text = "Continuar con Google",
                    color = textWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    text = "¿Ya tienes una cuenta?",
                    color = textMuted,
                    fontSize = 14.sp,
                )
                Text(
                    text = " Inicia sesión.",
                    color = goldPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    // Navegación hacia la pantalla de Login
                    modifier = Modifier.clickable{ onLoginClick() }
                )
            }
        }
    }
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = surfaseCard,
    unfocusedContainerColor = surfaseCard,
    focusedBorderColor = goldPrimary,
    unfocusedBorderColor = borderSubtle,
    focusedLabelColor = goldPrimary,
    unfocusedLabelColor = textMuted,
    focusedTextColor = textWhite,
    unfocusedTextColor = textWhite,
    focusedPlaceholderColor = textMuted
)

@Composable
private fun CampoErrorText(mensaje: String?) {
    if (mensaje != null) {
        Text(
            text = mensaje,
            color = androidx.compose.ui.graphics.Color(0xFFFF5252),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 4.dp)
        )
    }
}