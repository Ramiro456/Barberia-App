package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.SesionManager
import kotlinx.coroutines.launch
import android.util.Patterns
import com.example.barberia_app.remote.RetrofitClient

/**
 * ViewModel encargado de gestionar la lógica de negocio y el estado de la pantalla de inicio de sesión.
 * Proporciona validación de datos, manejo de errores y persistencia de sesión.
 *
 * @param application Referencia a la aplicación para acceder a recursos y base de datos local.
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = RetrofitClient.apiService

    /** Correo electrónico ingresado por el usuario. */
    var email by mutableStateOf("")
        private set

    /** Mensaje de error relacionado con el formato o presencia del correo electrónico. */
    var emailError by mutableStateOf<String?>(null)
        private set

    /** Contraseña ingresada por el usuario. */
    var password by mutableStateOf("")
        private set

    /** Mensaje de error relacionado con la presencia de la contraseña. */
    var passwordError by mutableStateOf<String?>(null)
        private set

    /** Define si el texto de la contraseña debe mostrarse o enmascararse. */
    var isPasswordVisible by mutableStateOf(false)
        private set

    /** Mensaje de error general proveniente del servidor o de la conexión. */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Determina si el botón de inicio de sesión debe estar habilitado basándose en la presencia de datos. */
    val isLoginEnabled: Boolean
        get() = email.isNotBlank() && password.isNotBlank()

    /** Estado que define si se debe guardar la información del usuario en la base de datos local. */
    var recordarSesion by mutableStateOf(false)

    /**
     * Actualiza el valor del correo electrónico y reinicia los mensajes de error asociados.
     *
     * @param newEmail El nuevo texto del correo a asignar.
     */
    fun onEmailChange(newEmail: String){
        email = newEmail
        emailError = null
        errorMessage = null
    }

    /**
     * Actualiza el valor de la contraseña y reinicia los mensajes de error asociados.
     *
     * @param newPassword El nuevo texto de la contraseña a asignar.
     */
    fun onPasswordChange(newPassword: String){
        password = newPassword
        passwordError = null
        errorMessage = null
    }

    /**
     * Invierte el estado de visibilidad de la contraseña.
     */
    fun togglePasswordVisible(){
        isPasswordVisible = !isPasswordVisible
    }

    private fun validarCampos(): Boolean {
        var esValido = true
        // Valida que el correo no esté vacío y cumpla con el formato estándar de email
        if (email.isBlank()) {
            emailError = "El correo electrónico es obligatorio"
            esValido = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            emailError = "Ingresá un correo válido"
            esValido = false
        }

        // Valida que la contraseña no sea un campo en blanco
        if (password.isBlank()) {
            passwordError = "La contraseña es obligatoria"
            esValido = false
        }
        return esValido
    }

    fun login(onSucces: () -> Unit) {
        if (!validarCampos()) return
        viewModelScope.launch {
            try {
                val usuarioDto = apiService.login(email.trim(), password)
                val usuarioEntidad = usuarioDto.toEntity()

                val dao = BarberiaDatabase.getInstance(getApplication()).usuarioDao()
                dao.deleteAll()
                if (recordarSesion) {
                    dao.insert(usuarioEntidad)
                }

                SesionManager.usuarioActual = usuarioEntidad
                errorMessage = null
                onSucces()
            } catch (e: retrofit2.HttpException) {
                errorMessage = if (e.code() == 404) {
                    "Correo o contraseña incorrectos"
                } else {
                    "Error del servidor (${e.code()})"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Error: ${e.javaClass.simpleName} - ${e.localizedMessage}"
            }
        }
    }
}