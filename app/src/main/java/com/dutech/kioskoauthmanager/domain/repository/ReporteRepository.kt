package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.ReporteProducto
import com.dutech.kioskoauthmanager.domain.model.ReporteVentas

/**
 * Interfaz del repositorio de reportes.
 *
 * Define las operaciones disponibles para obtener reportes de productos y ventas.
 * Esta interfaz pertenece a la capa de DOMINIO y es implementada por la capa de DATA.
 *
 * Clean Architecture:
 * - La capa de dominio define el contrato (interface)
 * - La capa de data implementa la lógica de comunicación con el servidor
 *
 * @see data.repository.ReporteRepositoryImpl
 */
interface ReporteRepository {

    // ==================== REPORTES DE PRODUCTOS ====================

    /**
     * Obtiene el reporte de productos vendidos HOY.
     *
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend fun obtenerReporteProductosHoy(): Result<List<ReporteProducto>>

    /**
     * Obtiene el reporte de productos vendidos AYER.
     *
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend fun obtenerReporteProductosAyer(): Result<List<ReporteProducto>>

    /**
     * Obtiene el reporte de productos vendidos en la SEMANA actual.
     *
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend fun obtenerReporteProductosSemana(): Result<List<ReporteProducto>>

    /**
     * Obtiene el reporte de productos vendidos en el MES actual.
     *
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend fun obtenerReporteProductosMes(): Result<List<ReporteProducto>>

    /**
     * Obtiene el reporte de productos vendidos en el AÑO actual.
     *
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend fun obtenerReporteProductosAnio(): Result<List<ReporteProducto>>

    /**
     * Obtiene el reporte de productos vendidos en un rango de fechas personalizado.
     *
     * @param fechaInicio Fecha de inicio en formato "YYYY-MM-DD"
     * @param fechaFin Fecha de fin en formato "YYYY-MM-DD"
     * @return Result<List<ReporteProducto>> - Success con la lista de reportes o Failure con error
     */
    suspend fun obtenerReporteProductosPersonalizable(fechaInicio: String, fechaFin: String): Result<List<ReporteProducto>>

    // ==================== REPORTES DE VENTAS ====================

    /**
     * Obtiene el reporte de ventas de HOY.
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    suspend fun obtenerReporteVentasHoy(): Result<ReporteVentas>

    /**
     * Obtiene el reporte de ventas de AYER.
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    suspend fun obtenerReporteVentasAyer(): Result<ReporteVentas>

    /**
     * Obtiene el reporte de ventas de la SEMANA actual.
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    suspend fun obtenerReporteVentasSemana(): Result<ReporteVentas>

    /**
     * Obtiene el reporte de ventas del MES actual.
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    suspend fun obtenerReporteVentasMes(): Result<ReporteVentas>

    /**
     * Obtiene el reporte de ventas del AÑO actual.
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    suspend fun obtenerReporteVentasAnio(): Result<ReporteVentas>

    /**
     * Obtiene el reporte de ventas en un rango de fechas personalizado.
     *
     * @param fechaInicio Fecha de inicio en formato "YYYY-MM-DD"
     * @param fechaFin Fecha de fin en formato "YYYY-MM-DD"
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    suspend fun obtenerReporteVentasPersonalizable(fechaInicio: String, fechaFin: String): Result<ReporteVentas>
}