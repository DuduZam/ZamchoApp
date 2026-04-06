package com.dutech.kioskoauthmanager.presentation.Reporte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.*

/**
 * Factory para crear instancias de ReporteProductoViewModel.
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
 * @param obtenerReporteProductosHoyUseCase Caso de uso para reporte de hoy
 * @param obtenerReporteProductosAyerUseCase Caso de uso para reporte de ayer
 * @param obtenerReporteProductosSemanaUseCase Caso de uso para reporte de semana
 * @param obtenerReporteProductosMesUseCase Caso de uso para reporte de mes
 * @param obtenerReporteProductosAnioUseCase Caso de uso para reporte de año
 * @param obtenerReporteProductosPersonalizableUseCase Caso de uso para reporte personalizable
 */
class ReporteProductoViewModelFactory(
    private val obtenerReporteProductosHoyUseCase: ObtenerReporteProductosHoyUseCase,
    private val obtenerReporteProductosAyerUseCase: ObtenerReporteProductosAyerUseCase,
    private val obtenerReporteProductosSemanaUseCase: ObtenerReporteProductosSemanaUseCase,
    private val obtenerReporteProductosMesUseCase: ObtenerReporteProductosMesUseCase,
    private val obtenerReporteProductosAnioUseCase: ObtenerReporteProductosAnioUseCase,
    private val obtenerReporteProductosPersonalizableUseCase: ObtenerReporteProductosPersonalizableUseCase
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
     * @throws IllegalArgumentException Si el ViewModel solicitado no es ReporteProductoViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos que se esté solicitando ReporteProductoViewModel
        if (modelClass.isAssignableFrom(ReporteProductoViewModel::class.java)) {
            // Creamos y retornamos la instancia con las dependencias inyectadas
            return ReporteProductoViewModel(
                obtenerReporteProductosHoyUseCase = obtenerReporteProductosHoyUseCase,
                obtenerReporteProductosAyerUseCase = obtenerReporteProductosAyerUseCase,
                obtenerReporteProductosSemanaUseCase = obtenerReporteProductosSemanaUseCase,
                obtenerReporteProductosMesUseCase = obtenerReporteProductosMesUseCase,
                obtenerReporteProductosAnioUseCase = obtenerReporteProductosAnioUseCase,
                obtenerReporteProductosPersonalizableUseCase = obtenerReporteProductosPersonalizableUseCase
            ) as T
        }

        // Si se solicita un ViewModel diferente, lanzamos una excepción
        throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
    }
}