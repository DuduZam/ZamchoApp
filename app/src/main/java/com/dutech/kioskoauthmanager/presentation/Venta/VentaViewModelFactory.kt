package com.dutech.kioskoauthmanager.presentation.Venta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ActualizarEstadoVentaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ListarVentasDiaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ObtenerDetallesVentaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.RegistrarVentaUseCase

/**
 * Factory para crear instancias de VentaViewModel.
 *
 * Esta clase implementa el patrón Factory para crear ViewModels con dependencias.
 * Como NO estamos usando Hilt, necesitamos esta factory para inyectar los UseCases
 * manualmente en el ViewModel.
 *
 * Patrón Factory:
 * - Encapsula la lógica de creación de objetos complejos
 * - Permite inyectar dependencias al ViewModel
 * - Es requerido por ViewModelProvider para crear ViewModels personalizados
 *
 * @param registrarVentaUseCase Caso de uso para registrar venta
 * @param actualizarEstadoVentaUseCase Caso de uso para actualizar estado
 * @param listarVentasDiaUseCase Caso de uso para listar ventas del día
 * @param obtenerDetallesVentaUseCase Caso de uso para obtener detalles
 */
class VentaViewModelFactory(
    private val registrarVentaUseCase: RegistrarVentaUseCase,
    private val actualizarEstadoVentaUseCase: ActualizarEstadoVentaUseCase,
    private val listarVentasDiaUseCase: ListarVentasDiaUseCase,
    private val obtenerDetallesVentaUseCase: ObtenerDetallesVentaUseCase
) : ViewModelProvider.Factory {

    /**
     * Crea una instancia del ViewModel solicitado.
     *
     * Esta función es llamada automáticamente por ViewModelProvider cuando
     * se solicita un ViewModel. Verifica el tipo de ViewModel solicitado
     * y retorna una instancia apropiada con las dependencias inyectadas.
     *
     * @param modelClass La clase del ViewModel a crear
     * @return Una instancia del ViewModel solicitado
     * @throws IllegalArgumentException Si el ViewModel solicitado no es VentaViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos que se esté solicitando VentaViewModel
        if (modelClass.isAssignableFrom(VentaViewModel::class.java)) {
            // Creamos y retornamos la instancia con las dependencias inyectadas
            return VentaViewModel(
                registrarVentaUseCase = registrarVentaUseCase,
                actualizarEstadoVentaUseCase = actualizarEstadoVentaUseCase,
                listarVentasDiaUseCase = listarVentasDiaUseCase,
                obtenerDetallesVentaUseCase = obtenerDetallesVentaUseCase
            ) as T
        }

        // Si se solicita un ViewModel diferente, lanzamos una excepción
        throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
    }
}