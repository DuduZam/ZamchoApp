package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria

import com.dutech.kioskoauthmanager.domain.repository.CategoriaRepository

/**
 * Caso de uso para eliminar una categoría.
 *
 * Este UseCase valida los datos de entrada y marca una categoría
 * como eliminada (soft delete) en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de eliminación de una categoría con sus validaciones.
 *
 * @param categoriaRepository Repository para operaciones de categorías
 */
class EliminarCategoriaUseCase(
    private val categoriaRepository: CategoriaRepository
) {

    /**
     * Ejecuta el flujo completo de eliminación de una categoría.
     *
     * Pasos que realiza:
     * 1. Valida que el ID de la categoría sea válido
     * 2. Valida que el ID del dueño sea válido
     * 3. Elimina (marca como eliminada) la categoría en el servidor
     * 4. Retorna el resultado
     *
     * IMPORTANTE: Esta operación es un "soft delete", la categoría
     * NO se borra físicamente de la base de datos, solo se marca como eliminada.
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idCategoria ID de la categoría a eliminar (obligatorio)
     * @param idDueno ID del dueño que elimina la categoría (obligatorio)
     * @return Result<Boolean> - Success con true si se eliminó o Failure con error
     */
    suspend operator fun invoke(idCategoria: Int, idDueno: Int): Result<Boolean> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID de la categoría sea válido
        if (idCategoria <= 0) {
            return Result.failure(
                Exception("El ID de la categoría debe ser mayor a 0")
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
        return categoriaRepository.eliminarCategoria(
            idCategoria = idCategoria,
            idDueno = idDueno
        )
    }
}