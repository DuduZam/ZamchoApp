package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.domain.model.ReporteProducto
import com.dutech.kioskoauthmanager.domain.model.ReporteVentas
import com.dutech.kioskoauthmanager.domain.repository.ReporteRepository

/**
 * Implementación del repositorio de reportes.
 *
 * Esta clase implementa la interfaz ReporteRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos remota (GraphQL).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource remoto y convierte los datos usando mappers.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de comunicarse con el servidor para operaciones de reportes.
 *
 * @param remoteDataSource Fuente de datos remota (Apollo) inyectada
 */
class ReporteRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : ReporteRepository {

    // ==================== REPORTES DE PRODUCTOS ====================

    /**
     * Obtiene el reporte de productos vendidos HOY.
     *
     * Flujo:
     * 1. Ejecuta la query reporteProductosHoy a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<ReporteProducto>>
     *
     * @return Result<List<ReporteProducto>> - Success con la lista o Failure con error
     */
    override suspend fun obtenerReporteProductosHoy(): Result<List<ReporteProducto>> {
        val resultado = remoteDataSource.ejecutarReporteProductosHoy()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // Convertimos la lista de GraphQL a lista de dominio
                    val reportes = data.reporteProductosHoy.map { it.toDomain() }
                    Result.success(reportes)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de productos HOY")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de productos vendidos AYER.
     *
     * Flujo:
     * 1. Ejecuta la query reporteProductosAyer a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<ReporteProducto>>
     *
     * @return Result<List<ReporteProducto>> - Success con la lista o Failure con error
     */
    override suspend fun obtenerReporteProductosAyer(): Result<List<ReporteProducto>> {
        val resultado = remoteDataSource.ejecutarReporteProductosAyer()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reportes = data.reporteProductosAyer.map { it.toDomain() }
                    Result.success(reportes)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de productos AYER")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de productos vendidos en la SEMANA actual.
     *
     * Flujo:
     * 1. Ejecuta la query reporteProductosSemana a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<ReporteProducto>>
     *
     * @return Result<List<ReporteProducto>> - Success con la lista o Failure con error
     */
    override suspend fun obtenerReporteProductosSemana(): Result<List<ReporteProducto>> {
        val resultado = remoteDataSource.ejecutarReporteProductosSemana()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reportes = data.reporteProductosSemana.map { it.toDomain() }
                    Result.success(reportes)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de productos SEMANA")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de productos vendidos en el MES actual.
     *
     * Flujo:
     * 1. Ejecuta la query reporteProductosMes a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<ReporteProducto>>
     *
     * @return Result<List<ReporteProducto>> - Success con la lista o Failure con error
     */
    override suspend fun obtenerReporteProductosMes(): Result<List<ReporteProducto>> {
        val resultado = remoteDataSource.ejecutarReporteProductosMes()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reportes = data.reporteProductosMes.map { it.toDomain() }
                    Result.success(reportes)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de productos MES")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de productos vendidos en el AÑO actual.
     *
     * Flujo:
     * 1. Ejecuta la query reporteProductosAnio a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<ReporteProducto>>
     *
     * @return Result<List<ReporteProducto>> - Success con la lista o Failure con error
     */
    override suspend fun obtenerReporteProductosAnio(): Result<List<ReporteProducto>> {
        val resultado = remoteDataSource.ejecutarReporteProductosAnio()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reportes = data.reporteProductosAnio.map { it.toDomain() }
                    Result.success(reportes)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de productos AÑO")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de productos vendidos en un rango de fechas personalizado.
     *
     * Flujo:
     * 1. Ejecuta la query reporteProductosPersonalizable a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<ReporteProducto>>
     *
     * @param fechaInicio Fecha de inicio en formato "YYYY-MM-DD"
     * @param fechaFin Fecha de fin en formato "YYYY-MM-DD"
     * @return Result<List<ReporteProducto>> - Success con la lista o Failure con error
     */
    override suspend fun obtenerReporteProductosPersonalizable(
        fechaInicio: String,
        fechaFin: String
    ): Result<List<ReporteProducto>> {
        val resultado = remoteDataSource.ejecutarReporteProductosPersonalizable(
            fechaInicio = fechaInicio,
            fechaFin = fechaFin
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reportes = data.reporteProductosPersonalizable.map { it.toDomain() }
                    Result.success(reportes)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte personalizado de productos")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    // ==================== REPORTES DE VENTAS ====================

    /**
     * Obtiene el reporte de ventas de HOY.
     *
     * Flujo:
     * 1. Ejecuta la query reporteVentasHoy a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<ReporteVentas>
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    override suspend fun obtenerReporteVentasHoy(): Result<ReporteVentas> {
        val resultado = remoteDataSource.ejecutarReporteVentasHoy()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reporte = data.reporteVentasHoy.toDomain()
                    Result.success(reporte)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de ventas HOY")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de ventas de AYER.
     *
     * Flujo:
     * 1. Ejecuta la query reporteVentasAyer a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<ReporteVentas>
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    override suspend fun obtenerReporteVentasAyer(): Result<ReporteVentas> {
        val resultado = remoteDataSource.ejecutarReporteVentasAyer()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reporte = data.reporteVentasAyer.toDomain()
                    Result.success(reporte)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de ventas AYER")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de ventas de la SEMANA actual.
     *
     * Flujo:
     * 1. Ejecuta la query reporteVentasSemana a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<ReporteVentas>
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    override suspend fun obtenerReporteVentasSemana(): Result<ReporteVentas> {
        val resultado = remoteDataSource.ejecutarReporteVentasSemana()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reporte = data.reporteVentasSemana.toDomain()
                    Result.success(reporte)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de ventas SEMANA")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de ventas del MES actual.
     *
     * Flujo:
     * 1. Ejecuta la query reporteVentasMes a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<ReporteVentas>
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    override suspend fun obtenerReporteVentasMes(): Result<ReporteVentas> {
        val resultado = remoteDataSource.ejecutarReporteVentasMes()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reporte = data.reporteVentasMes.toDomain()
                    Result.success(reporte)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de ventas MES")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de ventas del AÑO actual.
     *
     * Flujo:
     * 1. Ejecuta la query reporteVentasAnio a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<ReporteVentas>
     *
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    override suspend fun obtenerReporteVentasAnio(): Result<ReporteVentas> {
        val resultado = remoteDataSource.ejecutarReporteVentasAnio()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reporte = data.reporteVentasAnio.toDomain()
                    Result.success(reporte)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte de ventas AÑO")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el reporte de ventas en un rango de fechas personalizado.
     *
     * Flujo:
     * 1. Ejecuta la query reporteVentasPersonalizable a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<ReporteVentas>
     *
     * @param fechaInicio Fecha de inicio en formato "YYYY-MM-DD"
     * @param fechaFin Fecha de fin en formato "YYYY-MM-DD"
     * @return Result<ReporteVentas> - Success con el reporte o Failure con error
     */
    override suspend fun obtenerReporteVentasPersonalizable(
        fechaInicio: String,
        fechaFin: String
    ): Result<ReporteVentas> {
        val resultado = remoteDataSource.ejecutarReporteVentasPersonalizable(
            fechaInicio = fechaInicio,
            fechaFin = fechaFin
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val reporte = data.reporteVentasPersonalizable.toDomain()
                    Result.success(reporte)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener reporte personalizado de ventas")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }
}