package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto

import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository
import kotlin.math.roundToInt

/**
 * Caso de uso para alternar la visibilidad de un producto existente.
 *
 * Este UseCase valida los datos de entrada y actualiza el nombre
 * de un Producto en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de modificación de una categoría con sus validaciones.
 *
 * @param productoRepository Repository para operaciones de productos
 */
class InterruptorVisibilidadProductoUseCase(
    private val productoRepository: ProductoRepository
) {

    /**
     * Ejecuta el flujo completo del cambio de visibilidad de un Producto.
     *
     * Pasos que realiza:
     * 1. Valida que el ID del producto sea válido
     * 2. Valida que el ID del dueño sea válido
     * 3. Actualiza la visibilidad del Producto en el servidor a través del repository
     * 4. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idProducto ID del Producto a modificar (obligatorio)
     * @param idDueno ID del dueño que modifica el Producto (obligatorio)
     * @return Result<Producto> - Success con el Producto modificado o Failure con error
     */
    suspend operator fun invoke(
        idProducto : Int,
        idDueno : Int
    ): Result<Producto> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID del producto sea válido
        if (idProducto < 0) {
            return Result.failure(
                Exception("El ID del Producto debe ser mayor a 0")
            )
        }

        // Validamos que el ID del dueño sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // Ejecutamos la modificación a través del repository
        return productoRepository.interruptorVisibilidadProducto(
            idProducto = idProducto,
            idDueno = idDueno
        )
    }
}