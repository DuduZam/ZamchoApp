package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa una venta en la capa de dominio.
 *
 * Esta clase es independiente de cualquier framework o tecnología específica.
 * Se usa en toda la aplicación para manejar los datos de ventas del POS.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 *
 * Uso:
 * - Registrar nuevas ventas
 * - Listar ventas del día
 * - Cambiar estados de ventas (Pendiente → En preparación → Listo → Cancelado)
 * - Ver detalles de ventas
 */
data class Venta(
    /**
     * Identificador único de la venta en la base de datos.
     */
    val idVenta: Int,

    /**
     * ID del dueño que registró la venta.
     */
    val idDueno: Int,

    /**
     * ID de la jornada a la que pertenece la venta.
     * Una jornada agrupa todas las ventas de un día.
     */
    val idJornada: Int,

    /**
     * Fecha en que se realizó la venta.
     * Formato: "2025-01-17"
     */
    val fechaVenta: String,

    /**
     * Hora en que se realizó la venta.
     * Formato: "14:30:00"
     */
    val horaVenta: String,

    /**
     * Estado actual de la venta:
     * - 0 = Pendiente (pedido recién ingresado)
     * - 1 = En preparación (cocina trabajando)
     * - 2 = Listo (cliente puede recoger)
     * - 3 = Cancelado (no se procesa)
     */
    val estado: Int,

    /**
     * Forma de pago:
     * - false (0) = Efectivo
     * - true (1) = QR/Transferencia
     *
     * IMPORTANTE: Esta lógica debe coincidir EXACTAMENTE con el SP.
     */
    val formaPago: Boolean,

    /**
     * Total de la venta en Bolivianos.
     * Ejemplo: 45.50 Bs
     */
    val total: Float,

    /**
     * Razón por la que se canceló la venta (opcional).
     * Solo aplica cuando estado = 3 (Cancelado)
     */
    val razonCancelado: String?,

    /**
     * Fecha y hora de creación de la venta.
     * Formato ISO: "2025-01-17T14:30:00"
     */
    val fechaCreacion: String,

    /**
     * Fecha y hora de última modificación de la venta (opcional).
     * Formato ISO: "2025-01-17T14:35:00"
     */
    val fechaModificacion: String?
) {
    /**
     * Verifica si la venta está pendiente.
     */
    fun estaPendiente(): Boolean = estado == EstadoVenta.PENDIENTE

    /**
     * Verifica si la venta está en preparación.
     */
    fun estaEnPreparacion(): Boolean = estado == EstadoVenta.EN_PREPARACION

    /**
     * Verifica si la venta está lista.
     */
    fun estaLista(): Boolean = estado == EstadoVenta.LISTO

    /**
     * Verifica si la venta está cancelada.
     */
    fun estaCancelada(): Boolean = estado == EstadoVenta.CANCELADO

    /**
     * Verifica si la venta fue pagada en efectivo.
     *
     * CAMBIO: Ahora formaPago = false significa Efectivo
     */
    fun fueEfectivo(): Boolean = !formaPago

    /**
     * Verifica si la venta fue pagada por QR.
     *
     * CAMBIO: Ahora formaPago = true significa QR
     */
    fun fueQR(): Boolean = formaPago

    /**
     * Retorna el nombre legible del estado.
     */
    fun obtenerNombreEstado(): String {
        return when (estado) {
            EstadoVenta.PENDIENTE -> "Pendiente"
            EstadoVenta.EN_PREPARACION -> "En preparación"
            EstadoVenta.LISTO -> "Listo"
            EstadoVenta.CANCELADO -> "Cancelado"
            else -> "Desconocido"
        }
    }

    /**
     * Retorna el nombre legible de la forma de pago.
     */
    fun obtenerNombreFormaPago(): String {
        return if (formaPago) "QR" else "Efectivo"
    }

    /**
     * Retorna el total formateado con 2 decimales.
     */
    fun totalFormateado(): String {
        return String.format("%.2f", total)
    }

    /**
     * Verifica si la venta puede cambiar a un estado específico.
     */
    fun puedeAvanzarA(nuevoEstado: Int): Boolean {
        return when (estado) {
            EstadoVenta.PENDIENTE -> nuevoEstado in listOf(
                EstadoVenta.EN_PREPARACION,
                EstadoVenta.CANCELADO
            )
            EstadoVenta.EN_PREPARACION -> nuevoEstado in listOf(
                EstadoVenta.LISTO,
                EstadoVenta.CANCELADO
            )
            EstadoVenta.LISTO -> false // Ya está lista, no puede avanzar más
            EstadoVenta.CANCELADO -> false // Cancelada, no puede cambiar
            else -> false
        }
    }

    companion object {
        /**
         * Constante que representa una venta vacía/no seleccionada.
         */
        val VENTA_VACIA = Venta(
            idVenta = 0,
            idDueno = 0,
            idJornada = 0,
            fechaVenta = "",
            horaVenta = "",
            estado = 0,
            formaPago = false,
            total = 0.0f,
            razonCancelado = null,
            fechaCreacion = "",
            fechaModificacion = null
        )
    }
}

/**
 * Constantes para los estados de venta.
 */
object EstadoVenta {
    const val PENDIENTE = 0
    const val EN_PREPARACION = 1
    const val LISTO = 2
    const val CANCELADO = 3
}

/**
 * Enum para colores asociados a cada estado (útil para UI).
 */
enum class ColorEstadoVenta {
    PENDIENTE,      // Color: Naranja/Amarillo
    EN_PREPARACION, // Color: Azul
    LISTO,          // Color: Verde
    CANCELADO       // Color: Rojo
}