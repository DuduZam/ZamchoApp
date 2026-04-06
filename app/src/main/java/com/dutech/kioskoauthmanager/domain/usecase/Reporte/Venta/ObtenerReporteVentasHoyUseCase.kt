package com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta

import com.dutech.kioskoauthmanager.domain.model.ReporteVentas
import com.dutech.kioskoauthmanager.domain.repository.ReporteRepository

/**
 * Caso de uso para obtener el reporte de ventas de HOY.
 *
 * Este UseCase obtiene las estadísticas generales de ventas del día actual.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación (GraphQL, etc).
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener el reporte de ventas de HOY.
 *
 * @param reporteRepository Repository para operaciones de reportes
 */
class ObtenerReporteVentasHoyUseCase(
    private val reporteRepository: ReporteRepository
) {

    /**
     * Ejecuta la consulta para obtener el reporte de ventas de HOY.
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    suspend operator fun invoke(): Result<ReporteVentas> {
        return reporteRepository.obtenerReporteVentasHoy()
    }
}