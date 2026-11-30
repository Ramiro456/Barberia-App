package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.Entidades.Usuario
import com.example.barberia_app.database.SesionManager
import com.example.barberia_app.remote.RetrofitClient
import com.example.barberia_app.remote.model.UsuarioDto
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application){
    private val apiService = RetrofitClient.apiService
    var nombre by mutableStateOf("")
        private set
    var nombreError by mutableStateOf<String?>(null)
        private set
    var apellido by mutableStateOf("")
        private set
    var apellidoError by mutableStateOf<String?>(null)
        private set
    var email by mutableStateOf("")
        private set
    var emailError by mutableStateOf<String?>(null)
        private set
    var telefono by mutableStateOf("")
        private set
    var telefonoError by mutableStateOf<String?>(null)
        private set
    var password by mutableStateOf("")
        private set
    var passwordError by mutableStateOf<String?>(null)
        private set
    var isPasswordVisibility by mutableStateOf(false)
        private set

    //funcion que no permite presionar el boton si los campos estan vacios
    val isRegisterEnable: Boolean
        get() = nombre.isNotBlank() &&
                apellido.isNotBlank() &&
                email.isNotBlank() &&
                telefono.isNotBlank() &&
                password.isNotBlank()

    fun onNombreChange(nuevoNombre: String){
        nombre = nuevoNombre
        nombreError = null
    }

    fun onApellidoChange(nuevoApellido: String){
        apellido = nuevoApellido
        apellidoError = null
    }

    fun onEmailChange(nuevoEmail: String){
        email = nuevoEmail
        emailError = null
    }

    fun onTelefonoChange(nuevoTelefono: String){
        telefono = nuevoTelefono
        telefonoError = null
    }

    fun onPasswordChange(nuevoPassword: String){
        password = nuevoPassword
        passwordError = null
    }

    fun togglePasswordVisibility(){ //invierte el valor del "ojo" de la contraseña
        isPasswordVisibility = !isPasswordVisibility
    }

    private fun validarCampos() : Boolean{
        var esValido = true;

        if (nombre.isBlank()) {
            nombreError = "El nombre es obligatorio";
            esValido = false
        }
        if (apellido.isBlank()) {
            apellidoError = "El apellido es obligatorio";
            esValido = false
        }
        if (email.isBlank()) {
            emailError = "El correo electrónico es obligatorio";
            esValido = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            emailError = "Ingresá un correo válido"
            esValido = false;
        }
        if (telefono.isBlank()) {
            telefonoError = "El número de teléfono es obligatorio";
            esValido = false
        }
        if (password.isBlank()) {
            passwordError = "La contraseña es obligatoria";
            esValido = false
        } else if (password.length < 6 ) {
            passwordError = "La contraseña debe tener al menos 6 caracteres"
            esValido = false
        }

        return esValido
    }

    fun register(onSuccess: () -> Unit) {
        if (!validarCampos()) return

        viewModelScope.launch {
            try {
                val nuevoDto = UsuarioDto(
                    nombre = nombre.trim(),
                    apellido = apellido.trim(),
                    email = email.trim(),
                    telefono = telefono.trim(),
                    password = password
                )
                val creado = apiService.registerUser(nuevoDto)
                val usuarioEntidad = creado.toEntity()

                val dao = BarberiaDatabase.getInstance(getApplication()).usuarioDao()
                dao.deleteAll()
                dao.insert(usuarioEntidad)

                SesionManager.usuarioActual = usuarioEntidad
                onSuccess()
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 409 || e.code() == 400) {
                    emailError = "Ese correo ya está registrado o los datos son inválidos"
                } else {
                    emailError = "Error del servidor (${e.code()})"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                emailError = "Error: ${e.javaClass.simpleName} - ${e.localizedMessage}"
            }
        }
    }
}