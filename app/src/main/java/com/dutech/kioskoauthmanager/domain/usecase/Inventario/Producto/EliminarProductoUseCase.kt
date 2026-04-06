package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto

import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository

/**
 * Caso de uso para eliminar un producto.
 *
 * Este UseCase valida los datos de entrada y marca un producto
 * como eliminado (soft delete) en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de eliminación de un producto con sus validaciones.
 *
 * @param productoRepository Repository para operaciones de productos
 */
class EliminarProductoUseCase(
    private val productoRepository: ProductoRepository
) {

    /**
     * Ejecuta el flujo completo de eliminación de un producto.
     *
     * Pasos que realiza:
     * 1. Valida que el ID del producto sea válido
     * 2. Valida que el ID del dueño sea válido
     * 3. Elimina (marca como eliminado) el producto en el servidor
     * 4. Retorna el resultado
     *
     * IMPORTANTE: Esta operación es un "soft delete", el producto
     * NO se borra físicamente de la base de datos, solo se marca como eliminado.
     * Esto permite mantener el historial de ventas y reportes consistentes.
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idProducto ID del producto a eliminar (obligatorio)
     * @param idDueno ID del dueño que elimina el producto (obligatorio)
     * @return Result<Boolean> - Success con true si se eliminó o Failure con error
     */
    suspend operator fun invoke(
        idProducto: Int,
        idDueno: Int
    ): Result<Boolean> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID del producto sea válido
        if (idProducto < 0) {
            return Result.failure(
                Exception("El ID del producto debe ser mayor a 0")
            )
        }

        // Validamos que el ID del dueño sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // ==================== ELIMINACIÓN EN EL SERVIDOR ====================

        // Ejecutamos la eliminación a través del repository
        return productoRepository.eliminarProducto(
            idProducto = idProducto,
            idDueno = idDueno
        )
    }
}