package com.dutech.kioskoauthmanager.presentation.autenticacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.usecase.autenticacion.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de Login.
 *
 * Este ViewModel maneja toda la lógica de la pantalla de login:
 * - Estado de los campos de texto (email, contraseña)
 * - Estado de la UI (cargando, error, éxito)
 * - Ejecución del login a través del UseCase
 *
 * MVVM Pattern: El ViewModel expone estados observables (StateFlow)
 * y funciones para que la UI interactúe con la lógica de negocio.
 *
 * @param loginUseCase Caso de uso para ejecutar el login
 */
class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    // ==================== ESTADOS DE LOS CAMPOS ====================

    /**
     * Estado privado mutable del campo de correo.
     * Solo el ViewModel puede modificarlo.
     */
    private val _correo = MutableStateFlow("")

    /**
     * Estado público inmutable del campo de correo.
     * La UI lo observa pero no puede modificarlo directamente.
     */
    val correo: StateFlow<String> = _correo.asStateFlow()

    /**
     * Estado privado mutable del campo de contraseña.
     */
    private val _contrasena = MutableStateFlow("")

    /**
     * Estado público inmutable del campo de contraseña.
     */
    val contrasena: StateFlow<String> = _contrasena.asStateFlow()

    /**
     * Estado privado mutable de visibilidad de contraseña.
     * true = visible (texto plano), false = oculta (puntos)
     */
    private val _contrasenaVisible = MutableStateFlow(false)

    /**
     * Estado público inmutable de visibilidad de contraseña.
     */
    val contrasenaVisible: StateFlow<Boolean> = _contrasenaVisible.asStateFlow()

    // ==================== ESTADO DE LA UI ====================

    /**
     * Estado privado mutable del proceso de login.
     * Representa los diferentes estados de la pantalla.
     */
    private val _estadoLogin = MutableStateFlow<EstadoLogin>(EstadoLogin.Inicial)

    /**
     * Estado público inmutable del proceso de login.
     * La UI lo observa para mostrar diferentes componentes según el estado.
     */
    val estadoLogin: StateFlow<EstadoLogin> = _estadoLogin.asStateFlow()

    // ==================== FUNCIONES PARA LA UI ====================

    /**
     * Actualiza el valor del campo de correo.
     *
     * La UI llama esta función cada vez que el usuario escribe en el TextField.
     *
     * @param nuevoCorreo El nuevo valor del correo
     */
    fun actualizarCorreo(nuevoCorreo: String) {
        _correo.value = nuevoCorreo
    }

    /**
     * Actualiza el valor del campo de contraseña.
     *
     * La UI llama esta función cada vez que el usuario escribe en el TextField.
     *
     * @param nuevaContrasena El nuevo valor de la contraseña
     */
    fun actualizarContrasena(nuevaContrasena: String) {
        _contrasena.value = nuevaContrasena
    }

    /**
     * Alterna la visibilidad de la contraseña.
     *
     * Cambia entre mostrar el texto plano o puntos/asteriscos.
     * La UI llama esta función cuando se presiona el ícono del ojo.
     */
    fun alternarVisibilidadContrasena() {
        _contrasenaVisible.value = !_contrasenaVisible.value
    }

    /**
     * Ejecuta el proceso de login.
     *
     * Esta función:
     * 1. Cambia el estado a Cargando
     * 2. Ejecuta el LoginUseCase
     * 3. Actualiza el estado según el resultado (Éxito o Error)
     *
     * La ejecución se hace en una coroutine del viewModelScope,
     * que se cancela automáticamente si el ViewModel se destruye.
     */
    fun ejecutarLogin() {
        // Lanzamos una coroutine en el scope del ViewModel
        viewModelScope.launch {
            // Cambiamos el estado a Cargando para mostrar un indicador en la UI
            _estadoLogin.value = EstadoLogin.Cargando

            // Ejecutamos el UseCase de login con los valores actuales
            val resultado = loginUseCase(
                correo = _correo.value,
                contrasena = _contrasena.value
            )

            // Actualizamos el estado según el resultado
            _estadoLogin.value = when {
                resultado.isSuccess -> {
                    // Login exitoso: obtenemos la sesión
                    val session = resultado.getOrNull()!!
                    EstadoLogin.Exitoso(session)
                }
                resultado.isFailure -> {
                    // Login fallido: obtenemos el mensaje de error
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error desconocido al iniciar sesión"
                    EstadoLogin.Error(mensaje)
                }
                else -> {
                    // Caso por defecto (no debería llegar aquí)
                    EstadoLogin.Error("Estado inesperado")
                }
            }
        }
    }

    /**
     * Resetea el estado del login a Inicial.
     *
     * Útil para limpiar mensajes de error cuando el usuario
     * vuelve a intentar hacer login.
     */
    fun resetearEstado() {
        _estadoLogin.value = EstadoLogin.Inicial
    }

    /**
     * Limpia todos los campos del formulario.
     *
     * Útil cuando se quiere resetear el formulario completamente.
     */
    fun limpiarFormulario() {
        _correo.value = ""
        _contrasena.value = ""
        _contrasenaVisible.value = false
        _estadoLogin.value = EstadoLogin.Inicial
    }
}

/**
 * Sealed class que representa los diferentes estados de la pantalla de login.
 *
 * Sealed class nos permite manejar todos los casos posibles de forma segura
 * con when expressions exhaustivas.
 */
sealed class EstadoLogin {
    /**
     * Estado inicial: El usuario aún no ha intentado hacer login.
     */
    data object Inicial : EstadoLogin()

    /**
     * Estado cargando: Se está ejecutando el login en el servidor.
     * La UI debe mostrar un indicador de progreso.
     */
    data object Cargando : EstadoLogin()

    /**
     * Estado exitoso: El login fue exitoso y tenemos la sesión del usuario.
     * La UI debe navegar a la pantalla principal.
     *
     * @param session La sesión del dueño autenticado
     */
    data class Exitoso(val session: DuenoSession) : EstadoLogin()

    /**
     * Estado error: El login falló por alguna razón.
     * La UI debe mostrar el mensaje de error.
     *
     * @param mensaje El mensaje de error a mostrar
     */
    data class Error(val mensaje: String) : EstadoLogin()
}