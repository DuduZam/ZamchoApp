package com.dutech.kioskoauthmanager.domain.usecase.Venta

import com.dutech.kioskoauthmanager.domain.model.DetalleVenta
import com.dutech.kioskoauthmanager.domain.repository.VentaRepository

/**
 * Caso de uso para obtener los detalles (productos) de una venta.
 *
 * Este UseCase valida el ID de entrada y obtiene todos los productos
 * que forman parte de una venta específica a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener los detalles de una venta.
 *
 * @param ventaRepository Repository para operaciones de ventas
 */
class ObtenerDetallesVentaUseCase(
    private val ventaRepository: VentaRepository
) {

    /**
     * Ejecuta la consulta para obtener los detalles de una venta.
     *
     * Pasos que realiza:
     * 1. Valida que el ID de la venta sea válido
     * 2. Consulta los detalles a través del repository
     * 3. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idVenta ID de la venta (obligatorio)
     * @return Result<List<DetalleVenta>> - Success con los detalles o Failure con error
     */
    suspend operator fun invoke(idVenta: Int): Result<List<DetalleVenta>> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID de la venta sea válido
        if (idVenta <= 0) {
            return Result.failure(
                Exception("El ID de la venta debe ser mayor a 0")
            )
        }

        // ==================== CONSULTA EN EL SERVIDOR ====================

        // Ejecutamos la consulta a través del repository
        val resultado = ventaRepository.obtenerDetallesVenta(idVenta)

        // Procesamos la lista si la consulta fue exitosa
        return when {
            resultado.isSuccess -> {
                val detalles = resultado.getOrNull() ?: emptyList()

                // Ordenamos por ID de detalle (orden de registro)
                val detallesOrdenados = detalles.sortedBy { it.idDetalle }

                Result.success(detallesOrdenados)
            }
            resultado.isFailure -> {
                resultado // Propagamos el error tal cual
            }
            else -> {
                Result.failure(Exception("Estado inesperado al obtener detalles"))
            }
        }
    }

    /**
     * Calcula el total de la venta sumando todos los subtotales.
     *
     * Esta función auxiliar es útil para verificar totales o cuando
     * no se tiene el objeto Venta completo.
     *
     * @param detalles Lista de detalles de la venta
     * @return Total de la venta
     */
    fun calcularTotal(detalles: List<DetalleVenta>): Float {
        return detalles.sumOf { it.subtotal.toDouble() }.toFloat()
    }

    /**
     * Cuenta la cantidad total de productos en la venta.
     *
     * @param detalles Lista de detalles de la venta
     * @return Cantidad total de productos
     */
    fun contarProductos(detalles: List<DetalleVenta>): Int {
        return detalles.sumOf { it.cantidad }
    }
}