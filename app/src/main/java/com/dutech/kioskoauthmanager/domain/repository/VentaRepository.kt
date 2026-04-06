package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.DetalleVenta
import com.dutech.kioskoauthmanager.domain.model.DetalleVentaInput
import com.dutech.kioskoauthmanager.domain.model.Venta

/**
 * Interfaz del repositorio de ventas.
 *
 * Define el contrato para manejar las operaciones de ventas en el sistema.
 * Esta interfaz pertenece a la capa de DOMINIO y NO conoce sobre GraphQL, Apollo,
 * ni ninguna tecnología de implementación.
 *
 * SOLID - Dependency Inversion Principle:
 * Las capas superiores (UseCase, ViewModel) dependen de esta ABSTRACCIÓN,
 * no de la implementación concreta (VentaRepositoryImpl).
 *
 * SOLID - Single Responsibility Principle:
 * Solo se encarga de operaciones relacionadas con ventas.
 */
interface VentaRepository {

    /**
     * Registra una nueva venta en el sistema.
     *
     * Ejecuta la mutation registrarVenta que crea una nueva venta
     * con sus respectivos detalles (productos).
     *
     * @param idDueno ID del dueño que registra la venta (obligatorio)
     * @param formaPago true = Efectivo, false = QR (obligatorio)
     * @param productos Lista de productos con sus cantidades (obligatorio)
     * @return Result<Venta> - Success con la venta creada o Failure con error
     */
    suspend fun registrarVenta(idDueno: Int, formaPago: Boolean, productos: List<DetalleVentaInput>): Result<Venta>

    /**
     * Actualiza el estado de una venta existente.
     *
     * Ejecuta la mutation actualizarEstadoVenta que cambia el estado
     * de la venta (Pendiente → En preparación → Listo → Cancelado).
     *
     * @param idVenta ID de la venta a actualizar (obligatorio)
     * @param nuevoEstado Nuevo estado de la venta (obligatorio)
     * @param idDueno ID del dueño que actualiza (opcional)
     * @param razonCancelado Razón de cancelación (opcional, solo si estado = 3)
     * @return Result<Venta> - Success con la venta actualizada o Failure con error
     */
    suspend fun actualizarEstadoVenta(idVenta: Int, nuevoEstado: Int, idDueno: Int?, razonCancelado: String?): Result<Venta>

    /**
     * Lista todas las ventas de un día específico.
     *
     * Ejecuta la query listarVentasDia que retorna todas las ventas
     * registradas en una fecha específica.
     *
     * @param fecha Fecha en formato "YYYY-MM-DD" (obligatorio)
     * @return Result<List<Venta>> - Success con la lista de ventas o Failure con error
     */
    suspend fun listarVentasDia(fecha: String): Result<List<Venta>>

    /**
     * Obtiene los detalles (productos) de una venta específica.
     *
     * Ejecuta la query detallesVentaId que retorna todos los productos
     * que forman parte de una venta.
     *
     * @param idVenta ID de la venta (obligatorio)
     * @return Result<List<DetalleVenta>> - Success con los detalles o Failure con error
     */
    suspend fun obtenerDetallesVenta(idVenta: Int): Result<List<DetalleVenta>>
}