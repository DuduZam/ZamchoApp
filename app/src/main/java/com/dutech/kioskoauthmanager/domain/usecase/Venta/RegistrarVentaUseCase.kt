package com.dutech.kioskoauthmanager.domain.usecase.Venta

import com.dutech.kioskoauthmanager.domain.model.DetalleVentaInput
import com.dutech.kioskoauthmanager.domain.model.Venta
import com.dutech.kioskoauthmanager.domain.repository.VentaRepository

/**
 * Caso de uso para registrar una nueva venta.
 *
 * Este UseCase valida los datos de entrada y registra una nueva venta
 * con sus respectivos productos en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de registro de una venta con sus validaciones.
 *
 * @param ventaRepository Repository para operaciones de ventas
 */
class RegistrarVentaUseCase(
    private val ventaRepository: VentaRepository
) {

    /**
     * Ejecuta el flujo completo de registro de una venta.
     *
     * Pasos que realiza:
     * 1. Valida que el ID del dueño sea válido
     * 2. Valida que la lista de productos no esté vacía
     * 3. Valida que cada producto tenga datos correctos
     * 4. Registra la venta en el servidor a través del repository
     * 5. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idDueno ID del dueño que registra la venta (obligatorio)
     * @param formaPago true = Efectivo, false = QR (obligatorio)
     * @param productos Lista de productos con sus cantidades (obligatorio)
     * @return Result<Venta> - Success con la venta creada o Failure con error
     */
    suspend operator fun invoke(
        idDueno: Int,
        formaPago: Boolean,
        productos: List<DetalleVentaInput>
    ): Result<Venta> {
        // ==================== VALIDACIÓN DE DUEÑO ====================

        // Validamos que el ID del dueño sea válido
        if (idDueno <= 0) {
            return Result.failure(Exception("El ID del dueño debe ser mayor a 0"))
        }

        // ==================== VALIDACIÓN DE PRODUCTOS ====================

        // Validamos que la lista de productos no esté vacía
        if (productos.isEmpty()) {
            return Result.failure(Exception("Debe agregar al menos un producto a la venta"))
        }

        // Validamos que cada producto tenga datos correctos
        productos.forEachIndexed { index, detalle ->
            if (detalle.idProducto <= 0) {
                return Result.failure(Exception("El producto #${index + 1} tiene un ID inválido"))
            }

            if (detalle.cantidad <= 0) {
                return Result.failure(Exception("El producto #${index + 1} debe tener cantidad mayor a 0"))
            }

            if (detalle.cantidad > 100) {
                return Result.failure(Exception("El producto #${index + 1} excede la cantidad máxima permitida (100)"))
            }
        }

        // Validamos que no haya productos duplicados
        val idsProductos = productos.map { it.idProducto }
        val idsUnicos = idsProductos.toSet()
        if (idsProductos.size != idsUnicos.size) {
            return Result.failure(Exception("No puede agregar el mismo producto dos veces. Aumente la cantidad en su lugar."))
        }

        // ==================== REGISTRO EN EL SERVIDOR ====================

        // Ejecutamos el registro a través del repository
        return ventaRepository.registrarVenta(
            idDueno = idDueno,
            formaPago = formaPago,
            productos = productos
        )
    }
}