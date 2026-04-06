package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosAnioQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosAyerQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosHoyQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosMesQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosPersonalizableQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosSemanaQuery
import com.dutech.kioskoauthmanager.domain.model.ReporteProducto

/**
 * Mapper que convierte entre diferentes representaciones de ReporteProducto.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL) a la capa de DOMINIO
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== REPORTE PRODUCTOS HOY ====================

/**
 * Convierte la respuesta de reporteProductosHoy al modelo de dominio.
 *
 * Apollo genera: ReporteProductosHoyQuery -> Data -> ReporteProductosHoy (lista) -> ReporteProducto (item)
 *
 * @receiver ReporteProductosHoyQuery.ReporteProductosHoy - Item de la lista
 * @return ReporteProducto - El modelo de dominio
 */
fun ReporteProductosHoyQuery.Data.ReporteProductosHoy.toDomain(): ReporteProducto {
    return ReporteProducto(
        nombreProducto = this.nombreProducto,
        cantidadVendida = this.cantidadVendida,
        ingresosTotales = this.ingresosTotales.toFloat(),
        ticketPromedio = this.ticketPromedio.toFloat(),
        porcentajeParticipacion = this.porcentajeParticipacion.toFloat(),
        estado = this.estado
    )
}

// ==================== REPORTE PRODUCTOS AYER ====================

/**
 * Convierte la respuesta de reporteProductosAyer al modelo de dominio.
 *
 * Apollo genera: ReporteProductosAyerQuery -> Data -> ReporteProductosAyer (lista) -> ReporteProducto (item)
 *
 * @receiver ReporteProductosAyerQuery.ReporteProductosAyer - Item de la lista
 * @return ReporteProducto - El modelo de dominio
 */
fun ReporteProductosAyerQuery.Data.ReporteProductosAyer.toDomain(): ReporteProducto {
    return ReporteProducto(
        nombreProducto = this.nombreProducto,
        cantidadVendida = this.cantidadVendida,
        ingresosTotales = this.ingresosTotales.toFloat(),
        ticketPromedio = this.ticketPromedio.toFloat(),
        porcentajeParticipacion = this.porcentajeParticipacion.toFloat(),
        estado = this.estado
    )
}

// ==================== REPORTE PRODUCTOS SEMANA ====================

/**
 * Convierte la respuesta de reporteProductosSemana al modelo de dominio.
 *
 * Apollo genera: ReporteProductosSemanaQuery -> Data -> ReporteProductosSemana (lista) -> ReporteProducto (item)
 *
 * @receiver ReporteProductosSemanaQuery.ReporteProductosSemana - Item de la lista
 * @return ReporteProducto - El modelo de dominio
 */
fun ReporteProductosSemanaQuery.Data.ReporteProductosSemana.toDomain(): ReporteProducto {
    return ReporteProducto(
        nombreProducto = this.nombreProducto,
        cantidadVendida = this.cantidadVendida,
        ingresosTotales = this.ingresosTotales.toFloat(),
        ticketPromedio = this.ticketPromedio.toFloat(),
        porcentajeParticipacion = this.porcentajeParticipacion.toFloat(),
        estado = this.estado
    )
}

// ==================== REPORTE PRODUCTOS MES ====================

/**
 * Convierte la respuesta de reporteProductosMes al modelo de dominio.
 *
 * Apollo genera: ReporteProductosMesQuery -> Data -> ReporteProductosMes (lista) -> ReporteProducto (item)
 *
 * @receiver ReporteProductosMesQuery.ReporteProductosMes - Item de la lista
 * @return ReporteProducto - El modelo de dominio
 */
fun ReporteProductosMesQuery.Data.ReporteProductosMe.toDomain(): ReporteProducto {
    return ReporteProducto(
        nombreProducto = this.nombreProducto,
        cantidadVendida = this.cantidadVendida,
        ingresosTotales = this.ingresosTotales.toFloat(),
        ticketPromedio = this.ticketPromedio.toFloat(),
        porcentajeParticipacion = this.porcentajeParticipacion.toFloat(),
        estado = this.estado
    )
}

// ==================== REPORTE PRODUCTOS AÑO ====================

/**
 * Convierte la respuesta de reporteProductosAnio al modelo de dominio.
 *
 * Apollo genera: ReporteProductosAnioQuery -> Data -> ReporteProductosAnio (lista) -> ReporteProducto (item)
 *
 * @receiver ReporteProductosAnioQuery.ReporteProductosAnio - Item de la lista
 * @return ReporteProducto - El modelo de dominio
 */
fun ReporteProductosAnioQuery.Data.ReporteProductosAnio.toDomain(): ReporteProducto {
    return ReporteProducto(
        nombreProducto = this.nombreProducto,
        cantidadVendida = this.cantidadVendida,
        ingresosTotales = this.ingresosTotales.toFloat(),
        ticketPromedio = this.ticketPromedio.toFloat(),
        porcentajeParticipacion = this.porcentajeParticipacion.toFloat(),
        estado = this.estado
    )
}

// ==================== REPORTE PRODUCTOS PERSONALIZABLE ====================

/**
 * Convierte la respuesta de reporteProductosPersonalizable al modelo de dominio.
 *
 * Apollo genera: ReporteProductosPersonalizableQuery -> Data -> ReporteProductosPersonalizable (lista) -> ReporteProducto (item)
 *
 * @receiver ReporteProductosPersonalizableQuery.ReporteProductosPersonalizable - Item de la lista
 * @return ReporteProducto - El modelo de dominio
 */
fun ReporteProductosPersonalizableQuery.Data.ReporteProductosPersonalizable.toDomain(): ReporteProducto {
    return ReporteProducto(
        nombreProducto = this.nombreProducto,
        cantidadVendida = this.cantidadVendida,
        ingresosTotales = this.ingresosTotales.toFloat(),
        ticketPromedio = this.ticketPromedio.toFloat(),
        porcentajeParticipacion = this.porcentajeParticipacion.toFloat(),
        estado = this.estado
    )
}