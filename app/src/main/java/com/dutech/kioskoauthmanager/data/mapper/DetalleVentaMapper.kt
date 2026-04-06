package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.DetallesVentaIdQuery
import com.dutech.kioskoauthmanager.domain.model.DetalleVenta
import com.dutech.kioskoauthmanager.domain.model.DetalleVentaInput
import com.dutech.kioskoauthmanager.data.remote.graphql.type.DetalleVentaInput as GraphQLDetalleVentaInput

/**
 * Mapper que convierte entre diferentes representaciones de DetalleVenta.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL) a la capa de DOMINIO
 * - Convierte datos de la capa de DOMINIO a inputs de GraphQL
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== DETALLES VENTA ID ====================

/**
 * Convierte la respuesta de detallesVentaId al modelo de dominio.
 *
 * Apollo genera: DetallesVentaIdQuery -> Data -> DetallesVentaId (lista) -> DetalleVenta (item)
 *
 * @receiver DetallesVentaIdQuery.DetallesVentaId - Item de la lista
 * @return DetalleVenta - El modelo de dominio
 */
fun DetallesVentaIdQuery.Data.DetallesVentaId.toDomain(): DetalleVenta {
    return DetalleVenta(
        idDetalle = this.idDetalle,
        idVenta = this.idVenta,
        idProducto = this.idProducto,
        cantidad = this.cantidad,
        subtotal = this.subtotal.toFloat(),
        fechaCreacion = this.fechaCreacion.toString()
    )
}

// ==================== INPUT: DOMAIN → GRAPHQL ====================

/**
 * Convierte un DetalleVentaInput del dominio al input de GraphQL.
 *
 * Esta función se usa al registrar una nueva venta, para convertir
 * los productos del dominio al formato que espera el servidor GraphQL.
 *
 * @receiver DetalleVentaInput - Input del dominio
 * @return GraphQLDetalleVentaInput - Input de GraphQL
 */
fun DetalleVentaInput.toGraphQLInput(): GraphQLDetalleVentaInput {
    return GraphQLDetalleVentaInput(
        idProducto = this.idProducto,
        cantidad = this.cantidad
    )
}

/**
 * Convierte una lista de DetalleVentaInput del dominio a inputs de GraphQL.
 *
 * @receiver List<DetalleVentaInput> - Lista de inputs del dominio
 * @return List<GraphQLDetalleVentaInput> - Lista de inputs de GraphQL
 */
fun List<DetalleVentaInput>.toGraphQLInputs(): List<GraphQLDetalleVentaInput> {
    return this.map { it.toGraphQLInput() }
}