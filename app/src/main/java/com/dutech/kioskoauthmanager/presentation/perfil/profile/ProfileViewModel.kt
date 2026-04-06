package com.dutech.kioskoauthmanager.presentation.perfil.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.Dueno
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObtenerDuenoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de Perfil (Detalles del Perfil).
 *
 * Este ViewModel maneja:
 * - Carga de datos completos del dueño desde el servidor
 * - Estado de carga (loading, success, error)
 * - Datos del perfil para mostrar en la UI
 *
 * MVVM Pattern: El ViewModel expone estados observables (StateFlow)
 * y funciones para que la UI interactúe con la lógica de negocio.
 *
 * @param obtenerDuenoUseCase Caso de uso para obtener los datos del dueño
 */
class ProfileViewModel(
    private val obtenerDuenoUseCase: ObtenerDuenoUseCase
) : ViewModel() {

    // ==================== ESTADO DE LA UI ====================

    /**
     * Estado privado mutable del perfil.
     * Representa los diferentes estados de la pantalla.
     */
    private val _estadoPerfil = MutableStateFlow<EstadoPerfil>(EstadoPerfil.Inicial)

    /**
     * Estado público inmutable del perfil.
     * La UI lo observa para mostrar diferentes componentes según el estado.
     */
    val estadoPerfil: StateFlow<EstadoPerfil> = _estadoPerfil.asStateFlow()

    // ==================== FUNCIONES PARA LA UI ====================

    /**
     * Carga los datos completos del dueño desde el servidor.
     *
     * Esta función:
     * 1. Cambia el estado a Cargando
     * 2. Ejecuta el ObtenerDuenoUseCase con el ID del dueño
     * 3. Actualiza el estado según el resultado (Éxito o Error)
     *
     * La ejecución se hace en una coroutine del viewModelScope,
     * que se cancela automáticamente si el ViewModel se destruye.
     *
     * @param idDueno El ID del dueño a consultar
     */
    fun cargarDatosDueno(idDueno: Int) {
        // Lanzamos una coroutine en el scope del ViewModel
        viewModelScope.launch {
            // Cambiamos el estado a Cargando para mostrar un indicador en la UI
            _estadoPerfil.value = EstadoPerfil.Cargando

            // Ejecutamos el UseCase para obtener los datos
            val resultado = obtenerDuenoUseCase(idDueno)

            // Actualizamos el estado según el resultado
            _estadoPerfil.value = when {
                resultado.isSuccess -> {
                    // Datos obtenidos exitosamente
                    val dueno = resultado.getOrNull()!!
                    EstadoPerfil.Exitoso(dueno)
                }
                resultado.isFailure -> {
                    // Error al obtener los datos
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error desconocido al cargar el perfil"
                    EstadoPerfil.Error(mensaje)
                }
                else -> {
                    // Caso por defecto (no debería llegar aquí)
                    EstadoPerfil.Error("Estado inesperado")
                }
            }
        }
    }

    /**
     * Recarga los datos del dueño.
     *
     * Útil para cuando el usuario hace "pull to refresh" o después
     * de modificar el perfil y quiere ver los cambios.
     *
     * @param idDueno El ID del dueño a recargar
     */
    fun recargarDatos(idDueno: Int) {
        cargarDatosDueno(idDueno)
    }

    /**
     * Resetea el estado a Inicial.
     *
     * Útil para limpiar errores o preparar para una nueva carga.
     */
    fun resetearEstado() {
        _estadoPerfil.value = EstadoPerfil.Inicial
    }
}

/**
 * Sealed class que representa los diferentes estados de la pantalla de perfil.
 *
 * Sealed class nos permite manejar todos los casos posibles de forma segura
 * con when expressions exhaustivas.
 */
sealed class EstadoPerfil {
    /**
     * Estado inicial: Aún no se han cargado los datos.
     */
    data object Inicial : EstadoPerfil()

    /**
     * Estado cargando: Se están obteniendo los datos del servidor.
     * La UI debe mostrar un indicador de progreso.
     */
    data object Cargando : EstadoPerfil()

    /**
     * Estado exitoso: Los datos se cargaron correctamente.
     * La UI debe mostrar los datos del dueño.
     *
     * @param dueno Los datos completos del dueño
     */
    data class Exitoso(val dueno: Dueno) : EstadoPerfil()

    /**
     * Estado error: Hubo un error al cargar los datos.
     * La UI debe mostrar el mensaje de error y un botón para reintentar.
     *
     * @param mensaje El mensaje de error a mostrar
     */
    data class Error(val mensaje: String) : EstadoPerfil()
}