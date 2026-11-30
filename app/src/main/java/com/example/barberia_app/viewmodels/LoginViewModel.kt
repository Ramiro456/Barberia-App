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

class LoginViewModel(application: Application) : AndroidViewModel(application){//LoginViewModel hereda de AndroidViewModel
private val apiService = RetrofitClient.apiService
    var email by mutableStateOf("") //estado donde se va a guardar el correo
        private set //con esto solo el ViewModel puede modificarlo, si la pantalla quiere modificarlo debe llamar a onEmailChange()
    var emailError by mutableStateOf<String?>(null)
        private set
    var password by mutableStateOf("")
        private set
    var passwordError by mutableStateOf<String?>(null)
        private set

    var isPasswordVisible by mutableStateOf(false) //indica si la contraseña se va a mostrar o no
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    val isLoginEnabled: Boolean //funcion para devolver los valores si no están vacíos
        get() = email.isNotBlank() && password.isNotBlank()

    var recordarSesion by mutableStateOf(false)

    fun onEmailChange(newEmail: String){ //funcion puente entre la pantalla y el ViewModel, sirve para cambiar el contenido de la variable
        email = newEmail
        emailError = null
        errorMessage = null
    }

    fun onPasswordChange(newPassword: String){
        password = newPassword
        passwordError = null
        errorMessage = null
    }

    fun togglePasswordVisible(){ //invierte el valor del "ojo" de la contraseña
        isPasswordVisible = !isPasswordVisible
    }

    private fun validarCampos(): Boolean {
        var esValido = true
        if (email.isBlank()) {
            emailError = "El correo electrónico es obligatorio"
            esValido = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            emailError = "Ingresá un correo válido"
            esValido = false
        }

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