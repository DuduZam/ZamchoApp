package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.Producto

/**
 * Interfaz del repositorio de productos.
 *
 * Define el contrato para manejar las operaciones CRUD de productos.
 * Esta interfaz pertenece a la capa de DOMINIO y NO conoce sobre GraphQL, Apollo,
 * ni ninguna tecnología de implementación.
 *
 * SOLID - Dependency Inversion Principle:
 * Las capas superiores (UseCase, ViewModel) dependen de esta ABSTRACCIÓN,
 * no de la implementación concreta (ProductoRepositoryImpl).
 *
 * SOLID - Single Responsibility Principle:
 * Solo se encarga de operaciones CRUD de productos.
 */
interface ProductoRepository {

    /**
     * Obtiene todos los productos del sistema.
     *
     * Ejecuta la query listarProductos y retorna la lista completa
     * de productos que están marcados como NO eliminados.
     * Estos son los productos que se muestran en la pantalla de Productos.
     *
     * @return Result<List<Producto>> - Success con la lista de productos o Failure con error
     */
    suspend fun listarProductos(): Result<List<Producto>>

    /**
     * Obtiene el proximo id correlativo para un nuevo producto.
     *
     * Ejecuta la query proximoIdProducto y retorna el próximo ID de producto.
     *
     * @return Result<Int> - Success con el proximo ID de producto o Failure con error
     */
    suspend fun proximoIdProducto(): Result<Int>

    /**
     * Crea un nuevo producto en el sistema.
     *
     * Ejecuta la mutation crearProducto y retorna el producto creado.
     *
     * @param nombre Nombre del producto (obligatorio)
     * @param precio Precio del producto (obligatorio)
     * @param idCategoria ID de la categoría del producto (obligatorio)
     * @param idDueno ID del dueño que crea el producto (obligatorio)
     * @param fotoUrl URL de la foto del producto (opcional)
     * @return Result<Producto> - Success con el producto creado o Failure con error
     */
    suspend fun crearProducto(
        nombre: String,
        precio: Float,
        idCategoria: Int,
        idDueno: Int,
        fotoUrl: String?
    ): Result<Producto>

    /**
     * Actualiza los datos de un producto existente.
     *
     * Ejecuta la mutation actualizarProducto y retorna el producto actualizado.
     * Solo los campos no nulos serán actualizados.
     *
     * @param idProducto ID del producto a actualizar (obligatorio)
     * @param idDueno ID del dueño que actualiza el producto (obligatorio)
     * @param nombre Nuevo nombre del producto (opcional)
     * @param precio Nuevo precio del producto (opcional)
     * @param fotoUrl Nueva URL de foto del producto (opcional)
     * @param idCategoria Nuevo ID de categoría (opcional)
     * @return Result<Producto> - Success con el producto actualizado o Failure con error
     */
    suspend fun actualizarProducto(
        idProducto: Int,
        idDueno: Int,
        nombre: String?,
        precio: Float?,
        fotoUrl: String?,
        idCategoria: Int?
    ): Result<Producto>

    /**
     * Alterna la visibilidad de un producto (visible/oculto).
     *
     * Ejecuta la mutation interruptorVisibilidadProducto que cambia
     * el estado de visibilidad del producto:
     * - Si estaba visible (true), lo oculta (false)
     * - Si estaba oculto (false), lo hace visible (true)
     *
     * @param idProducto ID del producto (obligatorio)
     * @param idDueno ID del dueño que cambia la visibilidad (obligatorio)
     * @return Result<Producto> - Success con el producto actualizado o Failure con error
     */
    suspend fun interruptorVisibilidadProducto(
        idProducto: Int,
        idDueno: Int
    ): Result<Producto>

    /**
     * Elimina un producto del sistema (soft delete).
     *
     * Ejecuta la mutation eliminarProducto que marca el producto como eliminado.
     * El producto NO se borra físicamente de la base de datos.
     *
     * @param idProducto ID del producto a eliminar (obligatorio)
     * @param idDueno ID del dueño que elimina el producto (obligatorio)
     * @return Result<Boolean> - Success con true si se eliminó o Failure con error
     */
    suspend fun eliminarProducto(
        idProducto: Int,
        idDueno: Int
    ): Result<Boolean>


}