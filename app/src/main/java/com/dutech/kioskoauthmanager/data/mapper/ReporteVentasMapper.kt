package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasAnioQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasAyerQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasHoyQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasMesQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasPersonalizableQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasSemanaQuery
import com.dutech.kioskoauthmanager.domain.model.ReporteVentas

/**
 * Mapper que convierte entre diferentes representaciones de ReporteVentas.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL) a la capa de DOMINIO
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== REPORTE VENTAS HOY ====================

/**
 * Convierte la respuesta de reporteVentasHoy al modelo de dominio.
 *
 * Apollo genera: ReporteVentasHoyQuery -> Data -> ReporteVentasHoy
 *
 * @receiver ReporteVentasHoyQuery.ReporteVentasHoy - La respuesta del servidor
 * @return ReporteVentas - El modelo de dominio
 */
fun ReporteVentasHoyQuery.Data.ReporteVentasHoy.toDomain(): ReporteVentas {
    return ReporteVentas(
        cantidadPedidos = this.cantidadPedidos,
        cantidadPedidosExitosos = this.cantidadPedidosExitosos,
        cantidadPedidosCancelados = this.cantidadPedidosCancelados,
        totalIngresos = this.totalIngresos.toFloat(),
        pedidosEfectivo = this.pedidosEfectivo,
        ingresosEfectivo = this.ingresosEfectivo.toFloat(),
        pedidosQr = this.pedidosQr,
        ingresosQr = this.ingresosQr.toFloat(),
        horaPico = this.horaPico,
        ticketPromedio = this.ticketPromedio.toFloat(),
        horaInicioJornada = this.horaInicioJornada,
        horaFinJornada = this.horaFinJornada
    )
}

// ==================== REPORTE VENTAS AYER ====================

/**
 * Convierte la respuesta de reporteVentasAyer al modelo de dominio.
 *
 * Apollo genera: ReporteVentasAyerQuery -> Data -> ReporteVentasAyer
 *
 * @receiver ReporteVentasAyerQuery.ReporteVentasAyer - La respuesta del servidor
 * @return ReporteVentas - El modelo de dominio
 */
fun ReporteVentasAyerQuery.Data.ReporteVentasAyer.toDomain(): ReporteVentas {
    return ReporteVentas(
        cantidadPedidos = this.cantidadPedidos,
        cantidadPedidosExitosos = this.cantidadPedidosExitosos,
        cantidadPedidosCancelados = this.cantidadPedidosCancelados,
        totalIngresos = this.totalIngresos.toFloat(),
        pedidosEfectivo = this.pedidosEfectivo,
        ingresosEfectivo = this.ingresosEfectivo.toFloat(),
        pedidosQr = this.pedidosQr,
        ingresosQr = this.ingresosQr.toFloat(),
        horaPico = this.horaPico,
        ticketPromedio = this.ticketPromedio.toFloat(),
        horaInicioJornada = this.horaInicioJornada,
        horaFinJornada = this.horaFinJornada
    )
}

// ==================== REPORTE VENTAS SEMANA ====================

/**
 * Convierte la respuesta de reporteVentasSemana al modelo de dominio.
 *
 * Apollo genera: ReporteVentasSemanaQuery -> Data -> ReporteVentasSemana
 *
 * @receiver ReporteVentasSemanaQuery.ReporteVentasSemana - La respuesta del servidor
 * @return ReporteVentas - El modelo de dominio
 */
fun ReporteVentasSemanaQuery.Data.ReporteVentasSemana.toDomain(): ReporteVentas {
    return ReporteVentas(
        cantidadPedidos = this.cantidadPedidos,
        cantidadPedidosExitosos = this.cantidadPedidosExitosos,
        cantidadPedidosCancelados = this.cantidadPedidosCancelados,
        totalIngresos = this.totalIngresos.toFloat(),
        pedidosEfectivo = this.pedidosEfectivo,
        ingresosEfectivo = this.ingresosEfectivo.toFloat(),
        pedidosQr = this.pedidosQr,
        ingresosQr = this.ingresosQr.toFloat(),
        horaPico = this.horaPico,
        ticketPromedio = this.ticketPromedio.toFloat(),
        horaInicioJornada = this.horaInicioJornada,
        horaFinJornada = this.horaFinJornada
    )
}

// ==================== REPORTE VENTAS MES ====================

/**
 * Convierte la respuesta de reporteVentasMes al modelo de dominio.
 *
 * Apollo genera: ReporteVentasMesQuery -> Data -> ReporteVentasMes
 *
 * @receiver ReporteVentasMesQuery.ReporteVentasMes - La respuesta del servidor
 * @return ReporteVentas - El modelo de dominio
 */
fun ReporteVentasMesQuery.Data.ReporteVentasMes.toDomain(): ReporteVentas {
    return ReporteVentas(
        cantidadPedidos = this.cantidadPedidos,
        cantidadPedidosExitosos = this.cantidadPedidosExitosos,
        cantidadPedidosCancelados = this.cantidadPedidosCancelados,
        totalIngresos = this.totalIngresos.toFloat(),
        pedidosEfectivo = this.pedidosEfectivo,
        ingresosEfectivo = this.ingresosEfectivo.toFloat(),
        pedidosQr = this.pedidosQr,
        ingresosQr = this.ingresosQr.toFloat(),
        horaPico = this.horaPico,
        ticketPromedio = this.ticketPromedio.toFloat(),
        horaInicioJornada = this.horaInicioJornada,
        horaFinJornada = this.horaFinJornada
    )
}

// ==================== REPORTE VENTAS AÑO ====================

/**
 * Convierte la respuesta de reporteVentasAnio al modelo de dominio.
 *
 * Apollo genera: ReporteVentasAnioQuery -> Data -> ReporteVentasAnio
 *
 * @receiver ReporteVentasAnioQuery.ReporteVentasAnio - La respuesta del servidor
 * @return ReporteVentas - El modelo de dominio
 */
fun ReporteVentasAnioQuery.Data.ReporteVentasAnio.toDomain(): ReporteVentas {
    return ReporteVentas(
        cantidadPedidos = this.cantidadPedidos,
        cantidadPedidosExitosos = this.cantidadPedidosExitosos,
        cantidadPedidosCancelados = this.cantidadPedidosCancelados,
        totalIngresos = this.totalIngresos.toFloat(),
        pedidosEfectivo = this.pedidosEfectivo,
        ingresosEfectivo = this.ingresosEfectivo.toFloat(),
        pedidosQr = this.pedidosQr,
        ingresosQr = this.ingresosQr.toFloat(),
        horaPico = this.horaPico,
        ticketPromedio = this.ticketPromedio.toFloat(),
        horaInicioJornada = this.horaInicioJornada,
        horaFinJornada = this.horaFinJornada
    )
}

// ==================== REPORTE VENTAS PERSONALIZABLE ====================

/**
 * Convierte la respuesta de reporteVentasPersonalizable al modelo de dominio.
 *
 * Apollo genera: ReporteVentasPersonalizableQuery -> Data -> ReporteVentasPersonalizable
 *
 * @receiver ReporteVentasPersonalizableQuery.ReporteVentasPersonalizable - La respuesta del servidor
 * @return ReporteVentas - El modelo de dominio
 */
fun ReporteVentasPersonalizableQuery.Data.ReporteVentasPersonalizable.toDomain(): ReporteVentas {
    return ReporteVentas(
        cantidadPedidos = this.cantidadPedidos,
        cantidadPedidosExitosos = this.cantidadPedidosExitosos,
        cantidadPedidosCancelados = this.cantidadPedidosCancelados,
        totalIngresos = this.totalIngresos.toFloat(),
        pedidosEfectivo = this.pedidosEfectivo,
        ingresosEfectivo = this.ingresosEfectivo.toFloat(),
        pedidosQr = this.pedidosQr,
        ingresosQr = this.ingresosQr.toFloat(),
        horaPico = this.horaPico,
        ticketPromedio = this.ticketPromedio.toFloat(),
        horaInicioJornada = this.horaInicioJornada,
        horaFinJornada = this.horaFinJornada
    )
}