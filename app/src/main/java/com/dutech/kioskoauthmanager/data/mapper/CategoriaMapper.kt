package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.*
import com.dutech.kioskoauthmanager.domain.model.Categoria

/**
 * Mapper que convierte entre diferentes representaciones de Categoria.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL) a la capa de DOMINIO
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== LISTAR CATEGORÍAS ====================

/**
 * Convierte la respuesta de listarCategorias al modelo de dominio.
 *
 * Apollo genera: ListarCategoriasQuery -> Data -> ListarCategorias (lista) -> Categoria (item)
 *
 * @receiver ListarCategoriasQuery.ListarCategoria - Item de la lista
 * @return Categoria - El modelo de dominio
 */
fun ListarCategoriasQuery.Data.ListarCategoria.toDomain(): Categoria {
    return Categoria(
        idCategoria = this.idCategoria,
        nombre = this.nombre,
        eliminado = this.eliminado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

// ==================== CREAR CATEGORÍA ====================

/**
 * Convierte la respuesta de crearCategoria al modelo de dominio.
 *
 * Apollo genera: CrearCategoriaMutation -> Data -> CrearCategoria
 *
 * @receiver CrearCategoriaMutation.Data.CrearCategoria - La respuesta del servidor
 * @return Categoria - El modelo de dominio con la categoría creada
 */
fun CrearCategoriaMutation.Data.CrearCategoria.toDomain(): Categoria {
    return Categoria(
        idCategoria = this.idCategoria,
        nombre = this.nombre,
        eliminado = this.eliminado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

// ==================== MODIFICAR CATEGORÍA ====================

/**
 * Convierte la respuesta de modificarCategoria al modelo de dominio.
 *
 * Apollo genera: ModificarCategoriaMutation -> Data -> ModificarCategoria
 *
 * @receiver ModificarCategoriaMutation.Data.ModificarCategoria - La respuesta del servidor
 * @return Categoria - El modelo de dominio con la categoría modificada
 */
fun ModificarCategoriaMutation.Data.ModificarCategoria.toDomain(): Categoria {
    return Categoria(
        idCategoria = this.idCategoria,
        nombre = this.nombre,
        eliminado = this.eliminado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}