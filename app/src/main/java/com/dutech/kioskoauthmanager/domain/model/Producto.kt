package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa un producto en la capa de dominio.
 *
 * Esta clase es independiente de cualquier framework o tecnología específica.
 * Se usa en toda la aplicación para manejar los datos de productos.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 *
 * Uso:
 * - Listar productos visibles en la pantalla de ventas
 * - Crear/Modificar productos en el inventario
 * - Gestionar la visibilidad de productos
 * - Asociar productos a categorías
 */
data class Producto(
    /**
     * Identificador único del producto en la base de datos.
     */
    val idProducto: Int,

    /**
     * Nombre del producto.
     * Ejemplo: "Coca Cola 500ml", "Doritos Nacho", "Galletas Oreo", etc.
     */
    val nombre: String,

    /**
     * Precio del producto en la moneda local (Bolivianos).
     * Ejemplo: 5.0, 3.5, 10.0
     */
    val precio: Float,

    /**
     * URL de la foto del producto almacenada en el servidor.
     * Puede ser null si el producto no tiene imagen.
     * Ejemplo: "https://miservidor.com/images/producto_123.jpg"
     */
    val fotoUrl: String?,

    /**
     * ID de la categoría a la que pertenece el producto.
     * Ejemplo: 1 (Bebidas), 2 (Snacks), 3 (Golosinas)
     */
    val idCategoria: Int,

    /**
     * Indica si el producto está visible para la venta.
     * true = Se muestra en la pantalla de ventas
     * false = Oculto temporalmente (sin eliminar)
     */
    val visible: Boolean,

    /**
     * Indica si el producto está marcado como eliminado (soft delete).
     * true = Eliminado lógicamente
     * false = Activo en el sistema
     */
    val eliminado: Boolean,

    /**
     * Fecha y hora de creación del producto.
     * Formato ISO: "2025-01-17T10:30:00"
     */
    val fechaCreacion: String,

    /**
     * Fecha y hora de última modificación del producto (opcional).
     * Formato ISO: "2025-01-17T10:30:00"
     */
    val fechaModificacion: String?
) {

    /**
     * Función auxiliar que verifica si el producto está disponible para venta.
     *
     * Un producto está disponible si:
     * - NO está eliminado
     * - Está marcado como visible
     *
     * @return true si el producto está disponible, false en caso contrario
     */
    fun estaDisponibleParaVenta(): Boolean {
        return !eliminado && visible
    }

    /**
     * Función auxiliar que verifica si el producto está disponible para al listar en Producto.
     *
     * Un producto está disponible si:
     * - NO está eliminado
     *
     * @return true si el producto está disponible, false en caso contrario
     */
    fun estaDisponibleParaCatalogo(): Boolean {
        return !eliminado
    }

    /**
     * Función auxiliar que retorna el precio formateado con 2 decimales.
     *
     * @return String con el precio formateado. Ejemplo: "5.00", "3.50"
     */
    fun precioFormateado(): String {
        return String.format("%.2f", precio)
    }

    /**
     * Función auxiliar que verifica si el producto tiene imagen.
     *
     * @return true si tiene fotoUrl no nula y no vacía, false en caso contrario
     */
    fun tieneImagen(): Boolean {
        return !fotoUrl.isNullOrBlank()
    }

    /**
     * Función auxiliar que retorna la URL completa de la foto con el protocolo HTTP.
     *
     * @return La URL completa con protocolo, o null si no tiene foto
     */
    fun obtenerFotoUrlCompleta(): String? {
        return if (tieneImagen()) {
            "http://$fotoUrl"
        } else {
            null
        }
    }

    companion object {
        /**
         * Constante que representa un producto vacío/no seleccionado.
         * Útil para estados iniciales o validaciones.
         */
        val PRODUCTO_VACIO = Producto(
            idProducto = 0,
            nombre = "",
            precio = 0.0f,
            fotoUrl = null,
            idCategoria = 0,
            visible = true,
            eliminado = false,
            fechaCreacion = "",
            fechaModificacion = null
        )

        /**
         * Función auxiliar que verifica si un producto es válido.
         *
         * Un producto es válido si:
         * - Tiene un ID mayor a 0
         * - Tiene un nombre no vacío
         * - Tiene un precio mayor a 0
         * - Tiene una categoría asignada (ID > 0)
         *
         * @param producto El producto a validar
         * @return true si el producto es válido, false en caso contrario
         */
        fun esProductoValido(producto: Producto): Boolean {
            return producto.idProducto > 0 &&
                    producto.nombre.isNotBlank() &&
                    producto.precio > 0 &&
                    // producto.precio in PRECIO_MINIMO..PRECIO_MAXIMO &&
                    producto.idCategoria > 0
        }

        /**
         * Precio mínimo permitido para un producto.
         */
        const val PRECIO_MINIMO = 0.5f

        /**
         * Precio máximo permitido para un producto.
         */
        const val PRECIO_MAXIMO = 1000.0f
    }
}