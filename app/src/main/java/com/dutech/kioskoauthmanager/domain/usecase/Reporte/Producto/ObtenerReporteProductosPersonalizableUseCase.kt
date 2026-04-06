package com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto

import com.dutech.kioskoauthmanager.domain.model.ReporteProducto
import com.dutech.kioskoauthmanager.domain.repository.ReporteRepository

/**
 * Caso de uso para obtener el reporte de productos en un rango de fechas PERSONALIZABLE.
 *
 * Este UseCase obtiene las estadísticas de ventas de productos entre dos fechas específicas.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación (GraphQL, etc).
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener el reporte personalizado de productos.
 *
 * @param reporteRepository Repository para operaciones de reportes
 */
class ObtenerReporteProductosPersonalizableUseCase(
    private val reporteRepository: ReporteRepository
) {

    /**
     * Ejecuta la consulta para obtener el reporte personalizado de productos.
     *
     * Validaciones:
     * - Las fechas deben estar en formato "YYYY-MM-DD"
     * - La fecha de inicio debe ser anterior o igual a la fecha de fin
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param fechaInicio Fecha de inicio en formato "YYYY-MM-DD"
     * @param fechaFin Fecha de fin en formato "YYYY-MM-DD"
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend operator fun invoke(fechaInicio: String, fechaFin: String): Result<List<ReporteProducto>> {
        // Validación básica de formato de fecha (YYYY-MM-DD)
        val regexFecha = Regex("""^\d{4}-\d{2}-\d{2}$""")

        if (!regexFecha.matches(fechaInicio)) {
            return Result.failure(Exception("Formato de fecha de inicio inválido. Use YYYY-MM-DD"))
        }

        if (!regexFecha.matches(fechaFin)) {
            return Result.failure(Exception("Formato de fecha de fin inválido. Use YYYY-MM-DD"))
        }

        // Validación: fecha inicio debe ser <= fecha fin
        if (fechaInicio > fechaFin) {
            return Result.failure(Exception("La fecha de inicio debe ser anterior o igual a la fecha de fin"))
        }

        return reporteRepository.obtenerReporteProductosPersonalizable(fechaInicio, fechaFin)
    }
}