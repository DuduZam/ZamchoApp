package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa el detalle de una venta en la capa de dominio.
 *
 * Cada DetalleVenta representa UN producto dentro de una venta.
 * Una venta puede tener múltiples DetallesVenta (uno por cada producto).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO.
 *
 * Uso:
 * - Registrar productos en una venta
 * - Mostrar el detalle completo de una venta
 * - Calcular subtotales y totales
 */
data class DetalleVenta(
    /**
     * Identificador único del detalle en la base de datos.
     */
    val idDetalle: Int,

    /**
     * ID de la venta a la que pertenece este detalle.
     */
    val idVenta: Int,

    /**
     * ID del producto vendido.
     */
    val idProducto: Int,

    /**
     * Cantidad de unidades del producto.
     * Ejemplo: 3 (si se vendieron 3 Coca Colas)
     */
    val cantidad: Int,

    /**
     * Subtotal del detalle (precio × cantidad).
     * Ejemplo: Si el producto cuesta Bs. 5.00 y se vendieron 3 unidades,
     * el subtotal es 15.00
     */
    val subtotal: Float,

    /**
     * Fecha y hora de creación del detalle.
     * Formato ISO: "2025-01-17T14:30:00"
     */
    val fechaCreacion: String
) {
    /**
     * Retorna el subtotal formateado con 2 decimales.
     */
    fun subtotalFormateado(): String {
        return String.format("%.2f", subtotal)
    }

    /**
     * Calcula el precio unitario del producto.
     * (subtotal ÷ cantidad)
     */
    fun precioUnitario(): Float {
        return if (cantidad > 0) subtotal / cantidad else 0.0f
    }

    /**
     * Retorna el precio unitario formateado con 2 decimales.
     */
    fun precioUnitarioFormateado(): String {
        return String.format("%.2f", precioUnitario())
    }

    companion object {
        /**
         * Constante que representa un detalle vacío.
         */
        val DETALLE_VACIO = DetalleVenta(
            idDetalle = 0,
            idVenta = 0,
            idProducto = 0,
            cantidad = 0,
            subtotal = 0.0f,
            fechaCreacion = ""
        )
    }
}

/**
 * Data class auxiliar para registrar un nuevo detalle de venta.
 *
 * Se usa como input al registrar una nueva venta.
 * No incluye idDetalle ni fechaCreacion porque aún no existen.
 */
data class DetalleVentaInput(
    /**
     * ID del producto a vender.
     */
    val idProducto: Int,

    /**
     * Cantidad de unidades del producto.
     */
    val cantidad: Int
) {
    /**
     * Valida que el detalle sea correcto.
     */
    fun esValido(): Boolean {
        return idProducto > 0 && cantidad > 0
    }

    companion object {
        /**
         * Crea un DetalleVentaInput vacío.
         */
        val VACIO = DetalleVentaInput(
            idProducto = 0,
            cantidad = 0
        )
    }
}