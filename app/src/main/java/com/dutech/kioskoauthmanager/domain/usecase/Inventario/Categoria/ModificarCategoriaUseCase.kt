package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria

import com.dutech.kioskoauthmanager.domain.model.Categoria
import com.dutech.kioskoauthmanager.domain.repository.CategoriaRepository

/**
 * Caso de uso para modificar una categoría existente.
 *
 * Este UseCase valida los datos de entrada y actualiza el nombre
 * de una categoría en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de modificación de una categoría con sus validaciones.
 *
 * @param categoriaRepository Repository para operaciones de categorías
 */
class ModificarCategoriaUseCase(
    private val categoriaRepository: CategoriaRepository
) {

    /**
     * Ejecuta el flujo completo de modificación de una categoría.
     *
     * Pasos que realiza:
     * 1. Valida que el ID de la categoría sea válido
     * 2. Valida que el nombre no esté vacío
     * 3. Valida que el nombre tenga una longitud adecuada
     * 4. Valida que el ID del dueño sea válido
     * 5. Actualiza la categoría en el servidor a través del repository
     * 6. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param nombre Nuevo nombre de la categoría (obligatorio)
     * @param idCategoria ID de la categoría a modificar (obligatorio)
     * @param idDueno ID del dueño que modifica la categoría (obligatorio)
     * @return Result<Categoria> - Success con la categoría modificada o Failure con error
     */
    suspend operator fun invoke(
        nombre: String,
        idCategoria: Int,
        idDueno: Int
    ): Result<Categoria> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID de la categoría sea válido
        if (idCategoria <= 0) {
            return Result.failure(
                Exception("El ID de la categoría debe ser mayor a 0")
            )
        }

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

        // Validamos que el ID del dueño sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // ==================== MODIFICACIÓN EN EL SERVIDOR ====================

        // Limpiamos el nombre (trim) antes de enviarlo
        val nombreLimpio = nombre.trim().replaceFirstChar { it.uppercase() }

        // Ejecutamos la modificación a través del repository
        return categoriaRepository.modificarCategoria(
            nombre = nombreLimpio,
            idCategoria = idCategoria,
            idDueno = idDueno
        )
    }
}