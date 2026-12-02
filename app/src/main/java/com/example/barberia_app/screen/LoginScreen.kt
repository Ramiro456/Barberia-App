package com.example.barberia_app.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.barberia_app.ui.theme.backgroundDark
import com.example.barberia_app.ui.theme.borderSubtle
import com.example.barberia_app.ui.theme.goldPrimary
import com.example.barberia_app.ui.theme.surfaseCard
import com.example.barberia_app.ui.theme.textMuted
import com.example.barberia_app.ui.theme.textWhite
import com.example.barberia_app.components.BarberButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberia_app.R
import com.example.barberia_app.viewmodels.LoginViewModel
import androidx.compose.material3.Checkbox

/**
 * Pantalla de inicio de sesión de la aplicación.
 *
 * Proporciona la interfaz para que el usuario acceda a su cuenta, gestione sus turnos
 * y navegue hacia el registro o recuperación de contraseña. Utiliza [LoginViewModel]
 * para centralizar el estado de los campos de entrada, validaciones y la lógica de autenticación.
 *
 * @param onLoginSucess Callback ejecutado tras una autenticación exitosa.
 * @param onRegisterClick Callback para navegar a la pantalla de registro.
 * @param onForgotPasswordClick Callback para navegar a la recuperación de contraseña.
 * @param viewModel Instancia del ViewModel que gestiona los datos de sesión y errores.
 */
@Composable
fun LoginScreen(
    onLoginSucess: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDark)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ){
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .border(BorderStroke(2.dp, goldPrimary), shape = CircleShape),
                contentAlignment = Alignment.Center
            ){
                Icon(
                    painter = painterResource(id = R.drawable.ic_barber_scissors),
                    contentDescription = "Logo Tijeras",
                    tint = goldPrimary,
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Barber Shop",
                color = textWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = "Inicia sesión para gestionar tus turnos",
                color = textMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            OutlinedTextField(
                value = viewModel.email,
                onValueChange = { viewModel.onEmailChange(it) },
                label = { Text("Correo electrónico") },
                placeholder = { Text("ejemplo@correo.com") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Icono email",
                        tint = textMuted
                    )
                },
                isError = viewModel.emailError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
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
            )

            CampoErrorText(viewModel.emailError)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.password,
                onValueChange = { viewModel.onPasswordChange(it) },
                label = { Text("Contraseña") },
                placeholder = { Text("••••••••••••••••") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Icono Candado",
                        tint = textMuted
                    )
                },
                trailingIcon = {
                    val icon = if (viewModel.isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(onClick =  { viewModel.togglePasswordVisible() }) {
                        Icon(imageVector = icon, contentDescription = "Alternar Visibilidad", tint = textMuted)
                    }
                },
                isError = viewModel.passwordError != null,
                singleLine = true,
                visualTransformation = if (viewModel.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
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
            )
            CampoErrorText(viewModel.passwordError)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = viewModel.recordarSesion, // Estado de persistencia gestionado por el ViewModel
                    onCheckedChange = { viewModel.recordarSesion = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = goldPrimary,
                        uncheckedColor = textMuted,
                        checkmarkColor = backgroundDark
                    )
                )
                Text(
                    text = "Recordar sesión",
                    color = textMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable {
                        viewModel.recordarSesion = !viewModel.recordarSesion
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    color = goldPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onForgotPasswordClick()} // Navegación a recuperación
                )
            }

            viewModel.errorMessage?.let { mensajeError ->
                // Muestra errores globales de autenticación provenientes del servidor
                Text(
                    text = mensajeError,
                    color = androidx.compose.ui.graphics.Color(0xFFFF5252),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )
            }

            BarberButton(
                text = "Iniciar Sesión",
                onClick = {viewModel.login(onSucces = onLoginSucess) }, // Lógica de acceso
                enabled = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿No tienes una cuenta? ",
                    color = textMuted,
                    fontSize = 14.sp
                )
                Text(
                    text = "Regístrate",
                    color = goldPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onRegisterClick() } // Navegación a registro
                )
            }
        }
    }
}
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