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

/**
 * ViewModel encargado de la lógica de registro de nuevos usuarios.
 * Gestiona los estados de los campos del formulario, validaciones y la comunicación con la API.
 *
 * @param application Instancia de la aplicación para acceder a recursos y base de datos local.
 */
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

    /**
     * Determina si el botón de registro debe estar habilitado basándose en si los campos están vacíos.
     */
    val isRegisterEnable: Boolean
        // Regla: No permite presionar el botón si alguno de los campos principales está en blanco
        get() = nombre.isNotBlank() &&
                apellido.isNotBlank() &&
                email.isNotBlank() &&
                telefono.isNotBlank() &&
                password.isNotBlank()

    /**
     * Actualiza el estado del nombre y limpia posibles errores previos.
     * @param nuevoNombre El valor ingresado por el usuario.
     */
    fun onNombreChange(nuevoNombre: String){
        nombre = nuevoNombre
        nombreError = null
    }

    /**
     * Actualiza el estado del apellido y limpia posibles errores previos.
     * @param nuevoApellido El valor ingresado por el usuario.
     */
    fun onApellidoChange(nuevoApellido: String){
        apellido = nuevoApellido
        apellidoError = null
    }

    /**
     * Actualiza el estado del email y limpia posibles errores previos.
     * @param nuevoEmail El valor ingresado por el usuario.
     */
    fun onEmailChange(nuevoEmail: String){
        email = nuevoEmail
        emailError = null
    }

    /**
     * Actualiza el estado del teléfono y limpia posibles errores previos.
     * @param nuevoTelefono El valor ingresado por el usuario.
     */
    fun onTelefonoChange(nuevoTelefono: String){
        telefono = nuevoTelefono
        telefonoError = null
    }

    /**
     * Actualiza el estado de la contraseña y limpia posibles errores previos.
     * @param nuevoPassword El valor ingresado por el usuario.
     */
    fun onPasswordChange(nuevoPassword: String){
        password = nuevoPassword
        passwordError = null
    }

    /**
     * Alterna la visibilidad de la contraseña en la interfaz de usuario.
     */
    fun togglePasswordVisibility(){
        // Regla: Invierte el valor del estado para mostrar/ocultar el texto
        isPasswordVisibility = !isPasswordVisibility
    }

    private fun validarCampos() : Boolean{
        var esValido = true;

        if (nombre.isBlank()) { // Validación de campo obligatorio
            nombreError = "El nombre es obligatorio";
            esValido = false
        }
        if (apellido.isBlank()) { // Validación de campo obligatorio
            apellidoError = "El apellido es obligatorio";
            esValido = false
        }
        if (email.isBlank()) {
            emailError = "El correo electrónico es obligatorio";
            esValido = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            // Regla: Valida que el formato del correo sea sintácticamente correcto
            emailError = "Ingresá un correo válido"
            esValido = false;
        }
        if (telefono.isBlank()) { // Validación de campo obligatorio
            telefonoError = "El número de teléfono es obligatorio";
            esValido = false
        }
        if (password.isBlank()) { // Validación de campo obligatorio
            passwordError = "La contraseña es obligatoria";
            esValido = false
        } else if (password.length < 6 ) {
            // Regla: La contraseña debe cumplir con un mínimo de seguridad
            passwordError = "La contraseña debe tener al menos 6 caracteres"
            esValido = false
        }

        return esValido
    }

    /**
     * Ejecuta el proceso de registro del usuario ante la API y guarda la sesión localmente.
     * @param onSuccess Callback que se ejecuta cuando el registro es exitoso.
     */
    fun register(onSuccess: () -> Unit) {
        if (!validarCampos()) return

        viewModelScope.launch {
            try {
                val nuevoDto = UsuarioDto( // Creación del objeto de transferencia de datos
                    nombre = nombre.trim(),
                    apellido = apellido.trim(),
                    email = email.trim(),
                    telefono = telefono.trim(),
                    password = password
                )
                val creado = apiService.registerUser(nuevoDto)
                val usuarioEntidad = creado.toEntity()

                val dao = BarberiaDatabase.getInstance(getApplication()).usuarioDao()
                // Regla: Limpia cualquier sesión previa e inserta el nuevo usuario
                dao.deleteAll()
                dao.insert(usuarioEntidad)

                // Actualiza el singleton de gestión de sesión
                SesionManager.usuarioActual = usuarioEntidad
                onSuccess()
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 409 || e.code() == 400) {
                    // Regla: Manejo de errores específicos para correo duplicado o datos inválidos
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