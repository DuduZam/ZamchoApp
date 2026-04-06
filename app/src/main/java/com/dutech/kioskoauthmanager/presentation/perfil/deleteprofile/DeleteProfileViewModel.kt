package com.dutech.kioskoauthmanager.presentation.perfil.deleteprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.EliminarDuenoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la eliminacion de un dueño.
 *
 * Este ViewModel maneja:
 * - Ejecución de la eliminación
 * - Estados de la UI (cargando, éxito, error)
 *
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan múltiples repositories y contienen la lógica de negocio.
 *
 *
 * @param obtenerDuenoUseCase Caso de uso para obtener los datos del dueño
 * @param eliminarDuenoUseCase Caso de uso para eliminar el dueño
 */
class DeleteProfileViewModel(
    private val eliminarDuenoUseCase: EliminarDuenoUseCase
) : ViewModel() {

    // ==================== ESTADO DE LA UI ====================

    /**
     * Estado privado mutable de la eliminación.
     * Representa los diferentes estados de la pantalla.
     */
    private val _estadoEliminacion = MutableStateFlow<EstadoEliminacion>(EstadoEliminacion.Inicial)

    /**
     * Estado público inmutable de la eliminación.
     * La UI lo observa para mostrar diferentes componentes según el estado.
     */
    val estadoEliminacion: StateFlow<EstadoEliminacion> = _estadoEliminacion.asStateFlow()

    // ==================== ESTADO DEL DIÁLOGO DE CONFIRMACIÓN ====================

    /** Estado para controlar si el AlertDialog de confirmación debe ser visible. */
    private val _mostrarDialogoConfirmacion = MutableStateFlow(false)
    val mostrarDialogoConfirmacion: StateFlow<Boolean> = _mostrarDialogoConfirmacion.asStateFlow()

    /** * Muestra el diálogo de confirmación.
     * Llamado desde el 'onClick' del botón 'Eliminar Perfil'.
     */
    fun onEliminarPerfilClick() {
        _mostrarDialogoConfirmacion.value = true
    }

    /** * Oculta el diálogo de confirmación.
     * Llamado al presionar 'Cancelar' en el diálogo o al salir.
     */
    fun cancelarEliminacion() {
        _mostrarDialogoConfirmacion.value = false
    }

    // ==================== FUNCIÓN DE ELIMINACIÓN CONFIRMADA ====================
    /**
     * Elimina el dueño (solo se ejecuta tras la confirmación).
     *
     * @param idDueno El ID del dueño.
     */
    fun eliminarDuenoConfirmado(idDueno: Int) {
        // 1. Ocultar el diálogo
        cancelarEliminacion()

        viewModelScope.launch {
            // 2. Establecer el estado de carga
            _estadoEliminacion.value = EstadoEliminacion.Cargando

            val resultado = eliminarDuenoUseCase(idDueno = idDueno)

            when {
                resultado.isSuccess -> {
                    // Si la eliminación fue exitosa, mostramos un mensaje


                    _estadoEliminacion.value = EstadoEliminacion.Exitoso("Perfil Eliminado con éxito")
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al eliminar el dueño"
                    _estadoEliminacion.value = EstadoEliminacion.Error(mensaje)
                }
            }
        }
    }

    /**
     * Resetea el estado a Inicial.
     *
     * Útil para limpiar errores o preparar para una nueva carga.
     */
    fun resetearEstado() {
        _estadoEliminacion.value = EstadoEliminacion.Inicial
    }
}

/**
 * Sealed class que representa los diferentes estados del alertDialog de la eliminación.
 *
 * Sealed class nos permite manejar todos los casos posibles de forma segura
 * con when expressions exhaustivas.
 */
sealed class EstadoEliminacion {
    /**
     * Estado inicial: Aún no se han cargado los datos.
     */
    data object Inicial : EstadoEliminacion()

    /**
     * Estado cargando: Se están obteniendo los datos del servidor.
     * La UI debe mostrar un indicador de progreso.
     */
    data object Cargando : EstadoEliminacion()

    /**
     * Estado exitoso: Los datos se cargaron correctamente.
     * La UI debe mostrar los datos del dueño.
     *
     * @param mensaje El mensaje de éxito a mostrar
     */
    data class Exitoso(val mensaje: String) : EstadoEliminacion()

    /**
     * Estado error: Hubo un error al cargar los datos.
     * La UI debe mostrar el mensaje de error y un botón para reintentar.
     *
     * @param mensaje El mensaje de error a mostrar
     */
    data class Error(val mensaje: String) : EstadoEliminacion()
}