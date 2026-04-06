package com.dutech.kioskoauthmanager.presentation.Reporte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.*

/**
 * Factory para crear instancias de ReporteVentasViewModel.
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
 * @param obtenerReporteVentasHoyUseCase Caso de uso para reporte de hoy
 * @param obtenerReporteVentasAyerUseCase Caso de uso para reporte de ayer
 * @param obtenerReporteVentasSemanaUseCase Caso de uso para reporte de semana
 * @param obtenerReporteVentasMesUseCase Caso de uso para reporte de mes
 * @param obtenerReporteVentasAnioUseCase Caso de uso para reporte de año
 * @param obtenerReporteVentasPersonalizableUseCase Caso de uso para reporte personalizable
 */
class ReporteVentasViewModelFactory(
    private val obtenerReporteVentasHoyUseCase: ObtenerReporteVentasHoyUseCase,
    private val obtenerReporteVentasAyerUseCase: ObtenerReporteVentasAyerUseCase,
    private val obtenerReporteVentasSemanaUseCase: ObtenerReporteVentasSemanaUseCase,
    private val obtenerReporteVentasMesUseCase: ObtenerReporteVentasMesUseCase,
    private val obtenerReporteVentasAnioUseCase: ObtenerReporteVentasAnioUseCase,
    private val obtenerReporteVentasPersonalizableUseCase: ObtenerReporteVentasPersonalizableUseCase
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
     * @throws IllegalArgumentException Si el ViewModel solicitado no es ReporteVentasViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos que se esté solicitando ReporteVentasViewModel
        if (modelClass.isAssignableFrom(ReporteVentasViewModel::class.java)) {
            // Creamos y retornamos la instancia con las dependencias inyectadas
            return ReporteVentasViewModel(
                obtenerReporteVentasHoyUseCase = obtenerReporteVentasHoyUseCase,
                obtenerReporteVentasAyerUseCase = obtenerReporteVentasAyerUseCase,
                obtenerReporteVentasSemanaUseCase = obtenerReporteVentasSemanaUseCase,
                obtenerReporteVentasMesUseCase = obtenerReporteVentasMesUseCase,
                obtenerReporteVentasAnioUseCase = obtenerReporteVentasAnioUseCase,
                obtenerReporteVentasPersonalizableUseCase = obtenerReporteVentasPersonalizableUseCase
            ) as T
        }

        // Si se solicita un ViewModel diferente, lanzamos una excepción
        throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
    }
}