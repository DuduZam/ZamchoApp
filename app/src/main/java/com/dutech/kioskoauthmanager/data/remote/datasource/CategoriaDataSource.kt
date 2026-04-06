package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.dutech.kioskoauthmanager.data.remote.graphql.CrearCategoriaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.EliminarCategoriaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ListarCategoriasQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ModificarCategoriaMutation

/**
 * DataSource remoto para operaciones CRUD de categorías.
 *
 * Esta clase maneja exclusivamente las peticiones GraphQL relacionadas
 * con la gestión de categorías del inventario.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Es responsable de comunicarse con el servidor GraphQL.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de operaciones CRUD de categorías.
 *
 * @param apolloClient Cliente Apollo configurado para hacer peticiones GraphQL
 */
internal class CategoriaDataSource(private val apolloClient: ApolloClient) {
    /**
     * Ejecuta la query listarCategorias en el servidor GraphQL.
     *
     * Obtiene todas las categorías activas del sistema.
     *
     * @return Result<ListarCategoriasQuery.Data> - Resultado con la lista de categorías o error
     */
    suspend fun ejecutarListarCategorias(): Result<ListarCategoriasQuery.Data> {
        return try {
            val query = ListarCategoriasQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    /**
     * Ejecuta la mutation crearCategoria en el servidor GraphQL.
     *
     * Crea una nueva categoría en el sistema.
     *
     * @param nombre Nombre de la categoría (obligatorio)
     * @param idDueno ID del dueño que crea la categoría (obligatorio)
     * @return Result<CrearCategoriaMutation.Data> - Resultado con la categoría creada o error
     */
    suspend fun ejecutarCrearCategoria(
        nombre: String,
        idDueno: Int
    ): Result<CrearCategoriaMutation.Data> {
        return try {
            val mutation = CrearCategoriaMutation(
                nombre = nombre,
                idDueno = idDueno
            )
            val response = apolloClient.mutation(mutation).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    /**
     * Ejecuta la mutation modificarCategoria en el servidor GraphQL.
     *
     * Actualiza el nombre de una categoría existente.
     *
     * @param nombre Nuevo nombre de la categoría (obligatorio)
     * @param idCategoria ID de la categoría a modificar (obligatorio)
     * @param idDueno ID del dueño que modifica la categoría (obligatorio)
     * @return Result<ModificarCategoriaMutation.Data> - Resultado con la categoría modificada o error
     */
    suspend fun ejecutarModificarCategoria(
        nombre: String,
        idCategoria: Int,
        idDueno: Int
    ): Result<ModificarCategoriaMutation.Data> {
        return try {
            val mutation = ModificarCategoriaMutation(
                nombre = nombre,
                idCategoria = idCategoria,
                idDueno = idDueno
            )
            val response = apolloClient.mutation(mutation).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    /**
     * Ejecuta la mutation eliminarCategoria en el servidor GraphQL.
     *
     * Marca una categoría como eliminada (soft delete).
     *
     * @param idCategoria ID de la categoría a eliminar (obligatorio)
     * @param idDueno ID del dueño que elimina la categoría (obligatorio)
     * @return Result<EliminarCategoriaMutation.Data> - Resultado con true si se eliminó o error
     */
    suspend fun ejecutarEliminarCategoria(
        idCategoria: Int,
        idDueno: Int
    ): Result<EliminarCategoriaMutation.Data> {
        return try {
            val mutation = EliminarCategoriaMutation(
                idCategoria = idCategoria,
                idDueno = idDueno
            )
            val response = apolloClient.mutation(mutation).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }
}// CategoriasRemoteDataSource