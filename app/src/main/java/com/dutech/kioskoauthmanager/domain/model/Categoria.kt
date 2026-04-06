package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa una categoría en la capa de dominio.
 *
 * Esta clase es independiente de cualquier framework o tecnología específica.
 * Se usa en toda la aplicación para manejar los datos de categorías de productos.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 *
 * Uso:
 * - Listar categorías en la UI
 * - Crear/Modificar categorías
 * - Asociar productos a categorías
 */
data class Categoria(
    /**
     * Identificador único de la categoría en la base de datos.
     */
    val idCategoria: Int,

    /**
     * Nombre de la categoría.
     * Ejemplo: "Bebidas", "Snacks", "Golosinas", etc.
     */
    val nombre: String,

    /**
     * Indica si la categoría está marcada como eliminada (soft delete).
     */
    val eliminado: Boolean,

    /**
     * Fecha y hora de creación de la categoría.
     * Formato ISO: "2025-01-17T10:30:00"
     */
    val fechaCreacion: String,

    /**
     * Fecha y hora de última modificación de la categoría (opcional).
     * Formato ISO: "2025-01-17T10:30:00"
     */
    val fechaModificacion: String?
) {
    /**
     * Función auxiliar que verifica si la categoría está activa.
     *
     * Una categoría activa es aquella que NO está eliminada.
     *
     * @return true si la categoría está activa, false si está eliminada
     */
    fun estaActiva(): Boolean {
        return !eliminado
    }

    companion object {
        /**
         * Constante que representa una categoría vacía/no seleccionada.
         * Útil para estados iniciales o validaciones.
         */
        val CATEGORIA_VACIA = Categoria(
            idCategoria = 0,
            nombre = "",
            eliminado = false,
            fechaCreacion = "",
            fechaModificacion = null
        )

        /**
         * Función auxiliar que verifica si una categoría es válida.
         *
         * Una categoría es válida si tiene un ID mayor a 0 y un nombre no vacío.
         *
         * @param categoria La categoría a validar
         * @return true si la categoría es válida, false en caso contrario
         */
        fun esCategoriaValida(categoria: Categoria): Boolean {
            return categoria.idCategoria > 0 && categoria.nombre.isNotBlank()
        }
    }
}