package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.*
import com.dutech.kioskoauthmanager.domain.model.Producto

/**
 * Mapper que convierte entre diferentes representaciones de Producto.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL) a la capa de DOMINIO
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== LISTAR PRODUCTOS VISIBLES ====================

/**
 * Convierte la respuesta de listarProductos al modelo de dominio.
 *
 * Apollo genera: ListarProductosQuery -> Data -> ListarProductos (lista) -> Producto (item)
 *
 * @receiver ListarProductosQuery.ListarProductos - Item de la lista
 * @return Producto - El modelo de dominio
 */
fun ListarProductosQuery.Data.ListarProducto.toDomain(): Producto {
    return Producto(
        idProducto = this.idProducto,
        nombre = this.nombre,
        precio = this.precio.toFloat(),
        fotoUrl = this.fotoUrl,
        idCategoria = this.idCategoria,
        visible = this.visible,
        eliminado = this.eliminado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

// ==================== CREAR PRODUCTO ====================

/**
 * Convierte la respuesta de crearProducto al modelo de dominio.
 *
 * Apollo genera: CrearProductoMutation -> Data -> CrearProducto
 *
 * @receiver CrearProductoMutation.Data.CrearProducto - La respuesta del servidor
 * @return Producto - El modelo de dominio con el producto creado
 */
fun CrearProductoMutation.Data.CrearProducto.toDomain(): Producto {
    return Producto(
        idProducto = this.idProducto,
        nombre = this.nombre,
        precio = this.precio.toFloat(),
        fotoUrl = this.fotoUrl,
        idCategoria = this.idCategoria,
        visible = this.visible,
        eliminado = this.eliminado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

// ==================== ACTUALIZAR PRODUCTO ====================

/**
 * Convierte la respuesta de actualizarProducto al modelo de dominio.
 *
 * Apollo genera: ActualizarProductoMutation -> Data -> ActualizarProducto
 *
 * @receiver ActualizarProductoMutation.Data.ActualizarProducto - La respuesta del servidor
 * @return Producto - El modelo de dominio con el producto actualizado
 */
fun ActualizarProductoMutation.Data.ActualizarProducto.toDomain(): Producto {
    return Producto(
        idProducto = this.idProducto,
        nombre = this.nombre,
        precio = this.precio.toFloat(),
        fotoUrl = this.fotoUrl,
        idCategoria = this.idCategoria,
        visible = this.visible,
        eliminado = this.eliminado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

// ==================== INTERRUPTOR VISIBILIDAD PRODUCTO ====================

/**
 * Convierte la respuesta de interruptorVisibilidadProducto al modelo de dominio.
 *
 * Apollo genera: InterruptorVisibilidadProductoMutation -> Data -> InterruptorVisibilidadProducto
 *
 * @receiver InterruptorVisibilidadProductoMutation.Data.InterruptorVisibilidadProducto - La respuesta del servidor
 * @return Producto - El modelo de dominio con el producto actualizado
 */
fun InterruptorVisibilidadProductoMutation.Data.InterruptorVisibilidadProducto.toDomain(): Producto {
    return Producto(
        idProducto = this.idProducto,
        nombre = this.nombre,
        precio = this.precio.toFloat(),
        fotoUrl = this.fotoUrl,
        idCategoria = this.idCategoria,
        visible = this.visible,
        eliminado = this.eliminado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}