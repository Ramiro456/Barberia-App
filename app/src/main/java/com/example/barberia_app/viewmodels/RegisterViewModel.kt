package com.example.barberia_app.viewmodels

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberia_app.database.BarberiaDatabase
import com.example.barberia_app.database.Entidades.Usuario
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application){
    private val usuarioDao = BarberiaDatabase.getInstance(application).usuarioDao()
    var nombre by mutableStateOf("")
        private set
    var apellido by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var telefono by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var isPasswordVisibility by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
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
        errorMessage = null
    }

    fun onApellidoChange(nuevoApellido: String){
        apellido = nuevoApellido
        errorMessage = null
    }

    fun onEmailChange(nuevoEmail: String){
        email = nuevoEmail
        errorMessage = null
    }

    fun onTelefonoChange(nuevoTelefono: String){
        telefono = nuevoTelefono
        errorMessage = null
    }

    fun onPasswordChange(nuevoPassword: String){
        password = nuevoPassword
        errorMessage = null
    }

    fun togglePasswordVisibility(){ //invierte el valor del "ojo" de la contraseña
        isPasswordVisibility = !isPasswordVisibility
    }

    fun register(onSuccess: () -> Unit ){
        if(isRegisterEnable){
            viewModelScope.launch {
                val existente = usuarioDao.getByEmail(email.trim())
                if (existente != null) {
                    errorMessage = "Ese correo ya está registrado"
                } else {
                    val nuevoUsuario = Usuario(
                        nombre = nombre.trim(),
                        apellido = apellido.trim(),
                        email = email.trim(),
                        telefono = telefono.trim(),
                        password = password
                    )
                    usuarioDao.insert(nuevoUsuario)
                    errorMessage = null
                    onSuccess()
                }
            }
        }
    }
}