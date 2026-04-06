package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository

/**
 * Implementación del repositorio de productos.
 *
 * Esta clase implementa la interfaz ProductoRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos remota (GraphQL).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource remoto y convierte los datos usando mappers.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de comunicarse con el servidor para operaciones de productos.
 *
 * @param remoteDataSource Fuente de datos remota (Apollo) inyectada
 */
class ProductoRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : ProductoRepository {

    /**
     * Obtiene todos los productos NO eliminados del sistema.
     *
     * Flujo:
     * 1. Ejecuta la query listarProductos a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Retorna Result<List<Producto>>
     *
     * @return Result<List<Producto>> - Success con la lista o Failure con error
     */
    override suspend fun listarProductos(): Result<List<Producto>> {
        val resultado = remoteDataSource.ejecutarListarProductos()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // Convertimos la lista de GraphQL a lista de dominio
                    val productos = data.listarProductos.map { it.toDomain() }
                    Result.success(productos)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al listar productos")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Obtiene el proximo id correlativo para un nuevo producto.
     *
     * Flujo:
     * 1. Ejecuta la query proximoIdProducto a través del RemoteDataSource
     * 2. Retorna Result<Int>
     *
     * @return Result<Int> - Success con el id o Failure con error
     */
    override suspend fun proximoIdProducto(): Result<Int> {
        val resultado = remoteDataSource.ejecutarProximoIdProducto()

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // Asignamos el id a una variable
                    val proximoId = data.proximoIdProducto.toInt()
                    Result.success(proximoId)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener el id.")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Crea un nuevo producto en el sistema.
     *
     * Flujo:
     * 1. Ejecuta la mutation crearProducto a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<Producto>
     *
     * @param nombre Nombre del producto
     * @param precio Precio del producto
     * @param idCategoria ID de la categoría
     * @param idDueno ID del dueño que crea el producto
     * @param fotoUrl URL de la foto del producto (opcional)
     * @return Result<Producto> - Success con el producto creado o Failure con error
     */
    override suspend fun crearProducto(
        nombre: String,
        precio: Float,
        idCategoria: Int,
        idDueno: Int,
        fotoUrl: String?
    ): Result<Producto> {
        val resultado = remoteDataSource.ejecutarCrearProducto(
            nombre = nombre,
            precio = precio,
            idCategoria = idCategoria,
            idDueno = idDueno,
            fotoUrl = fotoUrl
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val producto = data.crearProducto.toDomain()
                    Result.success(producto)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al crear producto")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Actualiza los datos de un producto existente.
     *
     * Flujo:
     * 1. Ejecuta la mutation actualizarProducto a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<Producto>
     *
     * @param idProducto ID del producto a actualizar
     * @param idDueno ID del dueño que actualiza el producto
     * @param nombre Nuevo nombre del producto (opcional)
     * @param precio Nuevo precio del producto (opcional)
     * @param fotoUrl Nueva URL de foto (opcional)
     * @param idCategoria Nuevo ID de categoría (opcional)
     * @return Result<Producto> - Success con el producto actualizado o Failure con error
     */
    override suspend fun actualizarProducto(
        idProducto: Int,
        idDueno: Int,
        nombre: String?,
        precio: Float?,
        fotoUrl: String?,
        idCategoria: Int?
    ): Result<Producto> {
        val resultado = remoteDataSource.ejecutarActualizarProducto(
            idProducto = idProducto,
            idDueno = idDueno,
            nombre = nombre,
            precio = precio,
            fotoUrl = fotoUrl,
            idCategoria = idCategoria
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val producto = data.actualizarProducto.toDomain()
                    Result.success(producto)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al actualizar producto")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Alterna la visibilidad de un producto.
     *
     * Flujo:
     * 1. Ejecuta la mutation interruptorVisibilidadProducto a través del RemoteDataSource
     * 2. Transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<Producto>
     *
     * @param idProducto ID del producto
     * @param idDueno ID del dueño que cambia la visibilidad
     * @return Result<Producto> - Success con el producto actualizado o Failure con error
     */
    override suspend fun interruptorVisibilidadProducto(
        idProducto: Int,
        idDueno: Int
    ): Result<Producto> {
        val resultado = remoteDataSource.ejecutarInterruptorVisibilidadProducto(
            idProducto = idProducto,
            idDueno = idDueno
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    val producto = data.interruptorVisibilidadProducto.toDomain()
                    Result.success(producto)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al cambiar visibilidad")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }

    /**
     * Elimina un producto del sistema (soft delete).
     *
     * Flujo:
     * 1. Ejecuta la mutation eliminarProducto a través del RemoteDataSource
     * 2. Verifica si la operación fue exitosa
     * 3. Retorna Result<Boolean>
     *
     * @param idProducto ID del producto a eliminar
     * @param idDueno ID del dueño que elimina el producto
     * @return Result<Boolean> - Success con true si se eliminó o Failure con error
     */
    override suspend fun eliminarProducto(idProducto: Int, idDueno: Int): Result<Boolean> {
        val resultado = remoteDataSource.ejecutarEliminarProducto(
            idProducto = idProducto,
            idDueno = idDueno
        )

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // eliminarProducto retorna un Boolean
                    Result.success(data.eliminarProducto)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al eliminar producto")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }
}