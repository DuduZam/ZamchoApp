package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.Categoria

/**
 * Interfaz del repositorio de categorías.
 *
 * Define el contrato para manejar las operaciones CRUD de categorías.
 * Esta interfaz pertenece a la capa de DOMINIO y NO conoce sobre GraphQL, Apollo,
 * ni ninguna tecnología de implementación.
 *
 * SOLID - Dependency Inversion Principle:
 * Las capas superiores (UseCase, ViewModel) dependen de esta ABSTRACCIÓN,
 * no de la implementación concreta (CategoriaRepositoryImpl).
 *
 * SOLID - Single Responsibility Principle:
 * Solo se encarga de operaciones CRUD de categorías.
 */
interface CategoriaRepository {

    /**
     * Obtiene todas las categorías activas del sistema.
     *
     * Ejecuta la query listarCategorias y retorna la lista completa
     * de categorías que NO están marcadas como eliminadas.
     *
     * @return Result<List<Categoria>> - Success con la lista de categorías o Failure con error
     */
    suspend fun listarCategorias(): Result<List<Categoria>>

    /**
     * Crea una nueva categoría en el sistema.
     *
     * Ejecuta la mutation crearCategoria y retorna la categoría creada.
     *
     * @param nombre Nombre de la categoría (obligatorio)
     * @param idDueno ID del dueño que crea la categoría (obligatorio)
     * @return Result<Categoria> - Success con la categoría creada o Failure con error
     */
    suspend fun crearCategoria(nombre: String, idDueno: Int): Result<Categoria>

    /**
     * Modifica el nombre de una categoría existente.
     *
     * Ejecuta la mutation modificarCategoria y retorna la categoría actualizada.
     *
     * @param nombre Nuevo nombre de la categoría (obligatorio)
     * @param idCategoria ID de la categoría a modificar (obligatorio)
     * @param idDueno ID del dueño que modifica la categoría (obligatorio)
     * @return Result<Categoria> - Success con la categoría modificada o Failure con error
     */
    suspend fun modificarCategoria(
        nombre: String,
        idCategoria: Int,
        idDueno: Int
    ): Result<Categoria>

    /**
     * Elimina una categoría del sistema (soft delete).
     *
     * Ejecuta la mutation eliminarCategoria que marca la categoría como eliminada.
     *
     * @param idCategoria ID de la categoría a eliminar (obligatorio)
     * @param idDueno ID del dueño que elimina la categoría (obligatorio)
     * @return Result<Boolean> - Success con true si se eliminó o Failure con error
     */
    suspend fun eliminarCategoria(idCategoria: Int, idDueno: Int): Result<Boolean>
}