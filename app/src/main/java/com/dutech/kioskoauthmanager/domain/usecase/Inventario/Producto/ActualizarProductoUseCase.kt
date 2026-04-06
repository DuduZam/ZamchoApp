package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto

import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository
import kotlin.math.roundToInt


/**
 * Caso de uso para modificar un producto existente.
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
class ActualizarProductoUseCase(
    private val productoRepository: ProductoRepository
) {

    /**
     * Ejecuta el flujo completo de modificación de un Producto.
     *
     * Pasos que realiza:
     * 1. Valida que el ID del producto sea válido
     * 2. Valida que el ID del dueño sea válido
     * 3. Valida que el nombre no esté vacío
     * 4. Valida que el nombre tenga una longitud adecuada
     * 5. Validamos que el precio este dentro los valores adecuados
     * 6. Valida que el ID de la categoria sea válido
     * 7. Valida que la URL de la foto sea válida.
     * 8. Actualiza el Producto en el servidor a través del repository
     * 9. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idProducto ID del Producto a modificar (obligatorio)
     * @param idDueno ID del dueño que modifica el Producto (obligatorio)
     * @param nombre Nuevo nombre del Producto (opcional, null = no actualizar)
     * @param precio Nuevo precio del producto (opcional, null = no actualizar)
     * @param fotoUrl Nueva URL de foto del producto (opcional, null = no actualizar)
     * @param idCategoria Nuevo ID de categoría (opcional, null = no actualizar)
     * @param seEligioNuevaFoto Indica si el usuario eligió una nueva foto (opcional, false = no escogió nueva foto)
     * @return Result<Producto> - Success con el Producto modificado o Failure con error
     */
    suspend operator fun invoke(
        idProducto: Int,
        idDueno: Int,
        nombre: String? = null,
        precio: Float? = null,
        fotoUrl: String?  = null,
        idCategoria: Int?  = null,
        seEligioNuevaFoto: Boolean = false,
        seEliminoFoto: Boolean = false // <-- NUEVO PARÁMETRO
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

        // Validamos que al menos un campo se esté actualizando
        val hayAlgunCambio = listOfNotNull(
            nombre,
            precio,
            idCategoria
        ).isNotEmpty() || seEligioNuevaFoto || seEliminoFoto

        if (!hayAlgunCambio) {
            return Result.failure(
                Exception("Debe actualizar al menos un campo")
            )
        }

        // Si nombre no es null y no está en blanco, entonces normalizarlo.
        val nombreLimpio = nombre
            ?.takeIf { it.isNotBlank() } // solo pasa si no está en blanco
            ?.trim()
            ?.replaceFirstChar { it.uppercase() }

        // Si nombre no es null y no está en blanco, entonces validamos que tenga una longitud adecuada
        if (nombreLimpio != null) {
            if (nombreLimpio.length < 2) {
                return Result.failure(
                    Exception("El nombre debe tener al menos 2 caracteres")
                )
            }
            if (nombreLimpio.length > 50) {
                return Result.failure(
                    Exception("El nombre no puede tener más de 50 caracteres")
                )
            }
        }

        // Si precio no es null y no está en blanco, entonces validamos que este dentro los valores 1 a 500 Bs.
        val precioValidado = precio?.let {
            if (it !in 1f..500f) {
                return Result.failure(
                    Exception("Precio fuera de rango: $it")
                )
            }
            // Redondeamos a 2 decimales
            (it * 100).roundToInt() / 100f
        }

        // Si idCategoria no es null y no está en blanco, entonces validamos que sea válido
        if (idCategoria != null) {
            if (idCategoria <= 0) {
                return Result.failure(
                    Exception("El ID de la categoria debe ser mayor a 0")
                )
            }
        }

        // Ejecutamos la modificación a través del repository
        return productoRepository.actualizarProducto(
            idProducto = idProducto,
            idDueno = idDueno,
            nombre = nombreLimpio,
            precio = precioValidado,
            fotoUrl = fotoUrl,
            idCategoria = idCategoria
        )
    }
}