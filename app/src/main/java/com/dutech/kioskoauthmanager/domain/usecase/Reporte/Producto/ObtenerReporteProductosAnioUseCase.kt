package com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto

import com.dutech.kioskoauthmanager.domain.model.ReporteProducto
import com.dutech.kioskoauthmanager.domain.repository.ReporteRepository

/**
 * Caso de uso para obtener el reporte de productos vendidos en el AÑO actual.
 *
 * Este UseCase obtiene las estadísticas de ventas de productos del año en curso.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación (GraphQL, etc).
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener el reporte de productos del AÑO.
 *
 * @param reporteRepository Repository para operaciones de reportes
 */
class ObtenerReporteProductosAnioUseCase(
    private val reporteRepository: ReporteRepository
) {

    /**
     * Ejecuta la consulta para obtener el reporte de productos del AÑO.
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend operator fun invoke(): Result<List<ReporteProducto>> {
        return reporteRepository.obtenerReporteProductosAnio()
    }
}
