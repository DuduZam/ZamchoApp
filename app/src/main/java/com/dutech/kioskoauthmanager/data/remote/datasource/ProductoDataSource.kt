package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.ApolloException
import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.CrearProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.EliminarProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.InterruptorVisibilidadProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ListarProductosQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ProximoIdProductoQuery

/**
 * DataSource remoto para operaciones CRUD de Productos.
 *
 * Esta clase maneja exclusivamente las peticiones GraphQL relacionadas
 * con la gestión de productos del inventario.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Es responsable de comunicarse con el servidor GraphQL.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de operaciones CRUD de productos.
 *
 * @param apolloClient Cliente Apollo configurado para hacer peticiones GraphQL
 */
internal class ProductoDataSource(private val apolloClient: ApolloClient) {
    /**
     * Ejecuta la query listarProductos en el servidor GraphQL.
     *
     * Obtiene todos los productos no eliminados del sistema.
     * Estos productos son los que se muestran en la pantalla de Productos.
     *
     * @return Result<ListarProductosVisiblesQuery.Data> - Resultado con la lista de productos o error
     */
    suspend fun ejecutarListarProductos(): Result<ListarProductosQuery.Data> {
        return try {
            val query = ListarProductosQuery()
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
     * Ejecuta la query ProximoIdProductoQuery en el servidor GraphQL.
     *
     * Proporciona acceso al id correlativo que se asignará al siguiente producto creado.
     *
     * @return Result<ProximoIdProductoQuery.Data> - Resultado con el id o error
     */
    suspend fun ejecutarProximoIdProducto(): Result<ProximoIdProductoQuery.Data> {
        return try {
            val query = ProximoIdProductoQuery()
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
     * Ejecuta la mutation crearProducto en el servidor GraphQL.
     *
     * Crea un nuevo producto en el sistema.
     *
     * @param nombre Nombre del producto (obligatorio)
     * @param precio Precio del producto (obligatorio)
     * @param idCategoria ID de la categoría (obligatorio)
     * @param idDueno ID del dueño que crea el producto (obligatorio)
     * @param fotoUrl URL de la foto del producto (opcional)
     * @return Result<CrearProductoMutation.Data> - Resultado con el producto creado o error
     */
    suspend fun ejecutarCrearProducto(
        nombre: String,
        precio: Float,
        idCategoria: Int,
        idDueno: Int,
        fotoUrl: String?
    ): Result<CrearProductoMutation.Data> {
        return try {
            val mutation = CrearProductoMutation(
                nombre = nombre,
                precio = precio.toDouble(),
                idCategoria = idCategoria,
                idDueno = idDueno,
                fotoUrl = Optional.presentIfNotNull(fotoUrl)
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
     * Ejecuta la mutation actualizarProducto en el servidor GraphQL.
     *
     * Actualiza los datos de un producto existente.
     * Solo los campos no nulos serán actualizados.
     *
     * @param idProducto ID del producto a actualizar (obligatorio)
     * @param idDueno ID del dueño que actualiza el producto (obligatorio)
     * @param nombre Nuevo nombre del producto (opcional)
     * @param precio Nuevo precio del producto (opcional)
     * @param fotoUrl Nueva URL de foto (opcional)
     * @param idCategoria Nuevo ID de categoría (opcional)
     * @return Result<ActualizarProductoMutation.Data> - Resultado con el producto actualizado o error
     */
    suspend fun ejecutarActualizarProducto(
        idProducto: Int,
        idDueno: Int,
        nombre: String?,
        precio: Float?,
        fotoUrl: String?,
        idCategoria: Int?
    ): Result<ActualizarProductoMutation.Data> {
        return try {
            val mutation = ActualizarProductoMutation(
                idProducto = idProducto,
                idDueno = idDueno,
                nombre = Optional.presentIfNotNull(nombre),
                precio = Optional.presentIfNotNull(precio?.toDouble()),
                fotoUrl = Optional.presentIfNotNull(fotoUrl),
                idCategoria = Optional.presentIfNotNull(idCategoria)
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
     * Ejecuta la mutation interruptorVisibilidadProducto en el servidor GraphQL.
     *
     * Alterna el estado de visibilidad del producto.
     * Si estaba visible lo oculta, si estaba oculto lo hace visible.
     *
     * @param idProducto ID del producto (obligatorio)
     * @param idDueno ID del dueño que cambia la visibilidad (obligatorio)
     * @return Result<InterruptorVisibilidadProductoMutation.Data> - Resultado con el producto actualizado o error
     */
    suspend fun ejecutarInterruptorVisibilidadProducto(
        idProducto: Int,
        idDueno: Int
    ): Result<InterruptorVisibilidadProductoMutation.Data> {
        return try {
            val mutation = InterruptorVisibilidadProductoMutation(
                idProducto = idProducto,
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
     * Ejecuta la mutation eliminarProducto en el servidor GraphQL.
     *
     * Marca un producto como eliminado (soft delete).
     *
     * @param idProducto ID del producto a eliminar (obligatorio)
     * @param idDueno ID del dueño que elimina el producto (obligatorio)
     * @return Result<EliminarProductoMutation.Data> - Resultado con true si se eliminó o error
     */
    suspend fun ejecutarEliminarProducto(
        idProducto: Int,
        idDueno: Int
    ): Result<EliminarProductoMutation.Data> {
        return try {
            val mutation = EliminarProductoMutation(
                idProducto = idProducto,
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
}// ProductoRemoteDataSource