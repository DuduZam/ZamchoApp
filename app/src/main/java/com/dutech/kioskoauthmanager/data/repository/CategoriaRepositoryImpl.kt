package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.domain.model.Categoria
import com.dutech.kioskoauthmanager.domain.repository.CategoriaRepository

/**
 * Implementación del repositorio de categorías.
 *
 * Esta clase implementa la interfaz CategoriaRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos remota (GraphQL).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource remoto y convierte los datos usando mappers.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de comunicarse con el servidor para operaciones de categorías.
 *
 * @param remoteDataSource Fuente de datos remota (Apollo) inyectada
 */
class CategoriaRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : CategoriaRepository {

    /**
     * Obtiene todas las categorías activas del sistema.
     *
     * Flujo:
     * 1. Ejecuta la query listarCategorias a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<Categoria>>
     *
     * @return Result<List<Categoria>> - Success con la lista o Failure con error
     */
    override suspend fun listarCategorias(): Result<List<Categoria>> {
        val resultado = remoteDataSource.ejecutarListarCategorias()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // Convertimos la lista de GraphQL a lista de dominio
                    val categorias = data.listarCategorias.map { it.toDomain() }
                    Result.success(categorias)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al listar categorías")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Crea una nueva categoría en el sistema.
     *
     * Flujo:
     * 1. Ejecuta la mutation crearCategoria a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<Categoria>
     *
     * @param nombre Nombre de la categoría
     * @param idDueno ID del dueño que crea la categoría
     * @return Result<Categoria> - Success con la categoría creada o Failure con error
     */
    override suspend fun crearCategoria(nombre: String, idDueno: Int): Result<Categoria> {
        val resultado = remoteDataSource.ejecutarCrearCategoria(
            nombre = nombre,
            idDueno = idDueno
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val categoria = data.crearCategoria.toDomain()
                    Result.success(categoria)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al crear categoría")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Modifica el nombre de una categoría existente.
     *
     * Flujo:
     * 1. Ejecuta la mutation modificarCategoria a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<Categoria>
     *
     * @param nombre Nuevo nombre de la categoría
     * @param idCategoria ID de la categoría a modificar
     * @param idDueno ID del dueño que modifica la categoría
     * @return Result<Categoria> - Success con la categoría modificada o Failure con error
     */
    override suspend fun modificarCategoria(
        nombre: String,
        idCategoria: Int,
        idDueno: Int
    ): Result<Categoria> {
        val resultado = remoteDataSource.ejecutarModificarCategoria(
            nombre = nombre,
            idCategoria = idCategoria,
            idDueno = idDueno
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val categoria = data.modificarCategoria.toDomain()
                    Result.success(categoria)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al modificar categoría")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Elimina una categoría del sistema (soft delete).
     *
     * Flujo:
     * 1. Ejecuta la mutation eliminarCategoria a través del RemoteDataSource
     * 2. Verifica si la operación fue exitosa
     * 3. Retorna Result<Boolean>
     *
     * @param idCategoria ID de la categoría a eliminar
     * @param idDueno ID del dueño que elimina la categoría
     * @return Result<Boolean> - Success con true si se eliminó o Failure con error
     */
    override suspend fun eliminarCategoria(idCategoria: Int, idDueno: Int): Result<Boolean> {
        val resultado = remoteDataSource.ejecutarEliminarCategoria(
            idCategoria = idCategoria,
            idDueno = idDueno
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // eliminarCategoria retorna un Boolean
                    Result.success(data.eliminarCategoria)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al eliminar categoría")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }
}