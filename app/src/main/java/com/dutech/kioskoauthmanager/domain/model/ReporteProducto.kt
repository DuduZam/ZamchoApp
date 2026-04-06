package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa un reporte de producto en la capa de dominio.
 *
 * Este modelo contiene las estadísticas de venta de un producto en un período específico.
 * Se usa para mostrar los productos más vendidos, ingresos generados, etc.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 *
 * Uso:
 * - Dashboard de productos más vendidos
 * - Reportes de ingresos por producto
 * - Análisis de rendimiento de productos
 */
data class ReporteProducto(
    /**
     * Nombre del producto.
     * Ejemplo: "Coca Cola 500ml", "Doritos Nacho"
     */
    val nombreProducto: String,

    /**
     * Cantidad total vendida en el período.
     * Ejemplo: 150 unidades
     */
    val cantidadVendida: Int,

    /**
     * Ingresos totales generados por este producto en Bolivianos.
     * Ejemplo: 750.00 Bs (150 unidades × 5 Bs c/u)
     */
    val ingresosTotales: Float,

    /**
     * Ticket promedio por venta de este producto.
     * Ejemplo: 15.00 Bs (si se vendieron 50 ventas con este producto)
     */
    val ticketPromedio: Float,

    /**
     * Porcentaje de participación sobre el total de ingresos.
     * Ejemplo: 25.5% (este producto representa el 25.5% de los ingresos totales)
     */
    val porcentajeParticipacion: Float,

    /**
     * Estado del producto (opcional).
     * Puede indicar si está activo, agotado, etc.
     */
    val estado: String?
) {
    /**
     * Retorna los ingresos totales formateados con 2 decimales.
     *
     * @return String con los ingresos formateados. Ejemplo: "750.00"
     */
    fun ingresosFormateados(): String {
        return String.format("%.2f", ingresosTotales)
    }

    /**
     * Retorna el ticket promedio formateado con 2 decimales.
     *
     * @return String con el ticket formateado. Ejemplo: "15.00"
     */
    fun ticketPromedioFormateado(): String {
        return String.format("%.2f", ticketPromedio)
    }

    /**
     * Retorna el porcentaje de participación formateado con 1 decimal.
     *
     * @return String con el porcentaje formateado. Ejemplo: "25.5%"
     */
    fun porcentajeFormateado(): String {
        return String.format("%.1f%%", porcentajeParticipacion)
    }

    /**
     * Verifica si el producto tiene ventas en el período.
     *
     * @return true si se vendió al menos una unidad, false en caso contrario
     */
    fun tieneVentas(): Boolean {
        return cantidadVendida > 0
    }

    companion object {
        /**
         * Constante que representa un reporte vacío.
         */
        val REPORTE_VACIO = ReporteProducto(
            nombreProducto = "",
            cantidadVendida = 0,
            ingresosTotales = 0.0f,
            ticketPromedio = 0.0f,
            porcentajeParticipacion = 0.0f,
            estado = null
        )
    }
}