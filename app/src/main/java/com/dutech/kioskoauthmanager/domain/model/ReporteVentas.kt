package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa un reporte de ventas en la capa de dominio.
 *
 * Este modelo contiene las estadísticas generales de ventas en un período específico.
 * Incluye métricas de pedidos, ingresos, formas de pago y horarios.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 *
 * Uso:
 * - Dashboard general de ventas
 * - Reportes de ingresos del negocio
 * - Análisis de rendimiento por período
 */
data class ReporteVentas(
    /**
     * Cantidad total de pedidos (incluye exitosos y cancelados).
     */
    val cantidadPedidos: Int,

    /**
     * Cantidad de pedidos exitosos (estados: Pendiente, En Preparación, Listo).
     */
    val cantidadPedidosExitosos: Int,

    /**
     * Cantidad de pedidos cancelados.
     */
    val cantidadPedidosCancelados: Int,

    /**
     * Total de ingresos en Bolivianos (solo pedidos exitosos).
     */
    val totalIngresos: Float,

    /**
     * Cantidad de pedidos pagados en efectivo.
     */
    val pedidosEfectivo: Int,

    /**
     * Ingresos generados por pagos en efectivo.
     */
    val ingresosEfectivo: Float,

    /**
     * Cantidad de pedidos pagados por QR.
     */
    val pedidosQr: Int,

    /**
     * Ingresos generados por pagos QR.
     */
    val ingresosQr: Float,

    /**
     * Hora pico de ventas (hora con más pedidos).
     * Ejemplo: "14:00" (2:00 PM)
     */
    val horaPico: String?,

    /**
     * Ticket promedio por pedido exitoso.
     * Ejemplo: 35.50 Bs
     */
    val ticketPromedio: Float,

    /**
     * Hora de inicio de la jornada (primer pedido).
     * Ejemplo: "09:30"
     */
    val horaInicioJornada: String?,

    /**
     * Hora de fin de la jornada (cierre).
     * Ejemplo: "22:00"
     */
    val horaFinJornada: String?
) {
    /**
     * Retorna el total de ingresos formateado con 2 decimales.
     *
     * @return String con los ingresos formateados. Ejemplo: "1250.00"
     */
    fun totalIngresosFormateado(): String {
        return String.format("%.2f", totalIngresos)
    }

    /**
     * Retorna los ingresos en efectivo formateados con 2 decimales.
     *
     * @return String con los ingresos formateados. Ejemplo: "750.00"
     */
    fun ingresosEfectivoFormateado(): String {
        return String.format("%.2f", ingresosEfectivo)
    }

    /**
     * Retorna los ingresos por QR formateados con 2 decimales.
     *
     * @return String con los ingresos formateados. Ejemplo: "500.00"
     */
    fun ingresosQrFormateado(): String {
        return String.format("%.2f", ingresosQr)
    }

    /**
     * Retorna el ticket promedio formateado con 2 decimales.
     *
     * @return String con el ticket formateado. Ejemplo: "35.50"
     */
    fun ticketPromedioFormateado(): String {
        return String.format("%.2f", ticketPromedio)
    }

    /**
     * Calcula el porcentaje de pedidos exitosos sobre el total.
     *
     * @return Float con el porcentaje. Ejemplo: 85.5%
     */
    fun porcentajePedidosExitosos(): Float {
        return if (cantidadPedidos > 0) {
            (cantidadPedidosExitosos.toFloat() / cantidadPedidos) * 100
        } else {
            0f
        }
    }

    /**
     * Calcula el porcentaje de pedidos cancelados sobre el total.
     *
     * @return Float con el porcentaje. Ejemplo: 14.5%
     */
    fun porcentajePedidosCancelados(): Float {
        return if (cantidadPedidos > 0) {
            (cantidadPedidosCancelados.toFloat() / cantidadPedidos) * 100
        } else {
            0f
        }
    }

    /**
     * Retorna el porcentaje de pedidos exitosos formateado.
     *
     * @return String con el porcentaje. Ejemplo: "85.5%"
     */
    fun porcentajeExitososFormateado(): String {
        return String.format("%.1f%%", porcentajePedidosExitosos())
    }

    /**
     * Retorna el porcentaje de pedidos cancelados formateado.
     *
     * @return String con el porcentaje. Ejemplo: "14.5%"
     */
    fun porcentajeCanceladosFormateado(): String {
        return String.format("%.1f%%", porcentajePedidosCancelados())
    }

    /**
     * Verifica si hubo ventas en el período.
     *
     * @return true si hubo al menos un pedido, false en caso contrario
     */
    fun tieneVentas(): Boolean {
        return cantidadPedidos > 0
    }

    companion object {
        /**
         * Constante que representa un reporte vacío.
         */
        val REPORTE_VACIO = ReporteVentas(
            cantidadPedidos = 0,
            cantidadPedidosExitosos = 0,
            cantidadPedidosCancelados = 0,
            totalIngresos = 0.0f,
            pedidosEfectivo = 0,
            ingresosEfectivo = 0.0f,
            pedidosQr = 0,
            ingresosQr = 0.0f,
            horaPico = null,
            ticketPromedio = 0.0f,
            horaInicioJornada = null,
            horaFinJornada = null
        )
    }
}