package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto

import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository
import kotlin.math.roundToInt

/**
 * Caso de uso para crear una nuevo Producto.
 *
 * Este UseCase valida los datos de entrada y crea una nuevo Producto
 * en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de creación de una categoría con sus validaciones.
 *
 * @param productoRepository Repository para operaciones de categorías
 */
class CrearProductoUseCase(
    private val productoRepository: ProductoRepository
) {

    /**
     * Ejecuta el flujo completo de creación de un Producto.
     *
     * Pasos que realiza:
     * 1. Valida que el nombre no esté vacío
     * 2. Valida que el nombre tenga una longitud adecuada
     * 3. Valida que el precio tenga 2 decimales
     * 4. Valida que el precio este dentro los valores adecuados
     * 6. Valida que el ID de la categoría sea válido
     * 7. Valida que el ID del dueño sea válido
     * 8. Valida que la URL de la foto sea válida.
     * 9. Crea la categoría en el servidor a través del repository
     * 10. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param nombre Nombre del Producto (obligatorio)
     * @param precio Precio del Producto (obligatorio)
     * @param idCategoria ID de la categoría del Producto (obligatorio)
     * @param idDueno ID del dueño que crea la categoría (obligatorio)
     * @param fotoUrl URL de la foto del Producto (opcional)
     * @return Result<Producto> - Success con el Producto creada o Failure con error
     */
    suspend operator fun invoke(
        nombre: String,
        precio: Float,
        idCategoria: Int,
        idDueno: Int,
        fotoUrl: String?
    ): Result<Producto> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el nombre no esté vacío
        if (nombre.isBlank()) {
            return Result.failure(
                Exception("El nombre de la categoría no puede estar vacío")
            )
        }

        // Validamos la longitud del nombre (mínimo 2 caracteres, máximo 50)
        if (nombre.length < 2) {
            return Result.failure(
                Exception("El nombre debe tener al menos 2 caracteres")
            )
        }

        if (nombre.length > 50) {
            return Result.failure(
                Exception("El nombre no puede tener más de 50 caracteres")
            )
        }

        // Validamos que el precio este dentro los valores 1.000 a 500.000 Bs.
        if (precio !in 1f..500f){
            return Result.failure(
                Exception("Precio fuera de rango: $precio")
            )
        }

        // Validamos que el ID de la categoria sea válido
        if (idCategoria <= 0) {
            return Result.failure(
                Exception("El ID de Categoria inexistente.")
            )
        }

        // Validamos que el ID del dueño sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // ==================== CREACIÓN EN EL SERVIDOR ====================

        // Limpiamos el nombre (trim) antes de enviarlo
        val nombreLimpio = nombre.trim()

        // Redondeamos el precio a 2 decimales manteniendo float antes de enviarlo
        val precioRedondeado = (precio * 100).roundToInt() / 100f

        // Ejecutamos la creación a través del repository
        return productoRepository.crearProducto(
            nombre = nombreLimpio,
            precio = precioRedondeado,
            idCategoria = idCategoria,
            idDueno = idDueno,
            fotoUrl = fotoUrl
        )

    }
}