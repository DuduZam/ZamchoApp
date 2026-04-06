package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria

import com.dutech.kioskoauthmanager.domain.model.Categoria
import com.dutech.kioskoauthmanager.domain.repository.CategoriaRepository

/**
 * Caso de uso para listar todas las categorías activas.
 *
 * Este UseCase obtiene todas las categorías del sistema que NO están eliminadas.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación (GraphQL, etc).
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener la lista de categorías activas.
 *
 * @param categoriaRepository Repository para operaciones de categorías
 */
class ListarCategoriasUseCase(
    private val categoriaRepository: CategoriaRepository
) {

    /**
     * Ejecuta la consulta para obtener todas las categorías activas.
     *
     * Esta función no requiere validaciones complejas, simplemente
     * delega la consulta al repository.
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @return Result<List<Categoria>> - Success con la lista de categorías o Failure con error
     */
    suspend operator fun invoke(): Result<List<Categoria>> {
        // Ejecutamos la consulta a través del repository
        val resultado = categoriaRepository.listarCategorias()

        // Opcional: Podríamos filtrar o procesar la lista aquí si fuera necesario
        // Por ejemplo, ordenar alfabéticamente:
        return when {
            resultado.isSuccess -> {
                val categorias = resultado.getOrNull() ?: emptyList()
                // Ordenamos alfabéticamente por nombre
                val categoriasOrdenadas = categorias.sortedBy { it.nombre }
                Result.success(categoriasOrdenadas)
            }
            resultado.isFailure -> {
                resultado // Propagamos el error tal cual
            }
            else -> {
                Result.failure(Exception("Estado inesperado al listar categorías"))
            }
        }
    }
}