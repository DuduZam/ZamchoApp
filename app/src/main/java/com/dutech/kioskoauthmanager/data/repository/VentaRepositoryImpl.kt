package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.mapper.toGraphQLInputs
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.domain.model.DetalleVenta
import com.dutech.kioskoauthmanager.domain.model.DetalleVentaInput
import com.dutech.kioskoauthmanager.domain.model.Venta
import com.dutech.kioskoauthmanager.domain.repository.VentaRepository

/**
 * Implementación del repositorio de ventas.
 *
 * Esta clase implementa la interfaz VentaRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos remota (GraphQL).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource remoto y convierte los datos usando mappers.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de comunicarse con el servidor para operaciones de ventas.
 *
 * @param remoteDataSource Fuente de datos remota (Apollo) inyectada
 */
class VentaRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : VentaRepository {

    /**
     * Registra una nueva venta en el sistema.
     *
     * Flujo:
     * 1. Convierte los productos del dominio a inputs de GraphQL
     * 2. Ejecuta la mutation registrarVenta a través del RemoteDataSource
     * 3. Transforma la respuesta GraphQL a modelo de dominio
     * 4. Retorna Result<Venta>
     *
     * @param idDueno ID del dueño que registra la venta
     * @param formaPago true = Efectivo, false = QR
     * @param productos Lista de productos con sus cantidades
     * @return Result<Venta> - Success con la venta creada o Failure con error
     */
    override suspend fun registrarVenta(
        idDueno: Int,
        formaPago: Boolean,
        productos: List<DetalleVentaInput>
    ): Result<Venta> {
        // Convertimos los productos al formato GraphQL
        val productosGraphQL = productos.toGraphQLInputs()

        // Ejecutamos la mutation a través del RemoteDataSource
        val resultado = remoteDataSource.ejecutarRegistrarVenta(
            idDueno = idDueno,
            formaPago = formaPago,
            productos = productosGraphQL
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val venta = data.registrarVenta.toDomain()
                    Result.success(venta)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al registrar venta")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Actualiza el estado de una venta existente.
     *
     * Flujo:
     * 1. Ejecuta la mutation actualizarEstadoVenta a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<Venta>
     *
     * @param idVenta ID de la venta a actualizar
     * @param nuevoEstado Nuevo estado de la venta
     * @param idDueno ID del dueño que actualiza (opcional)
     * @param razonCancelado Razón de cancelación (opcional)
     * @return Result<Venta> - Success con la venta actualizada o Failure con error
     */
    override suspend fun actualizarEstadoVenta(
        idVenta: Int,
        nuevoEstado: Int,
        idDueno: Int?,
        razonCancelado: String?
    ): Result<Venta> {
        val resultado = remoteDataSource.ejecutarActualizarEstadoVenta(
            idVenta = idVenta,
            nuevoEstado = nuevoEstado,
            idDueno = idDueno,
            razonCancelado = razonCancelado
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val venta = data.actualizarEstadoVenta.toDomain()
                    Result.success(venta)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al actualizar estado")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Lista todas las ventas de un día específico.
     *
     * Flujo:
     * 1. Ejecuta la query listarVentasDia a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<Venta>>
     *
     * @param fecha Fecha en formato "YYYY-MM-DD"
     * @return Result<List<Venta>> - Success con la lista o Failure con error
     */
    override suspend fun listarVentasDia(fecha: String): Result<List<Venta>> {
        val resultado = remoteDataSource.ejecutarListarVentasDia(fecha)

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // Convertimos la lista de GraphQL a lista de dominio
                    val ventas = data.listarVentasDia.map { it.toDomain() }
                    Result.success(ventas)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al listar ventas")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene los detalles (productos) de una venta específica.
     *
     * Flujo:
     * 1. Ejecuta la query detallesVentaId a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<DetalleVenta>>
     *
     * @param idVenta ID de la venta
     * @return Result<List<DetalleVenta>> - Success con los detalles o Failure con error
     */
    override suspend fun obtenerDetallesVenta(idVenta: Int): Result<List<DetalleVenta>> {
        val resultado = remoteDataSource.ejecutarDetallesVentaId(idVenta)

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // Convertimos la lista de GraphQL a lista de dominio
                    val detalles = data.detallesVentaId.map { it.toDomain() }
                    Result.success(detalles)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener detalles")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }
}