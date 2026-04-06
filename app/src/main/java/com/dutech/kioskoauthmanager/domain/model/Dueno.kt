package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa los datos completos del dueño en la capa de dominio.
 *
 * Esta clase contiene TODOS los datos del dueño obtenidos de la query obtenerDueno,
 * a diferencia de DuenoSession que solo tiene los datos mínimos para la sesión.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 *
 * Uso:
 * - Pantalla de Perfil completo (mostrar todos los datos)
 * - Pantalla de Modificar Perfil (editar datos)
 */
data class Dueno(
    /**
     * Identificador único del dueño en la base de datos.
     */
    val idDueno: Int,

    /**
     * Primer nombre del dueño.
     */
    val primerNombre: String,

    /**
     * Segundo nombre del dueño (opcional).
     */
    val segundoNombre: String?,

    /**
     * Primer apellido del dueño.
     */
    val primerApellido: String,

    /**
     * Segundo apellido del dueño.
     */
    val segundoApellido: String,

    /**
     * Apodo o nickname del dueño (opcional).
     */
    val apodo: String?,

    /**
     * Correo electrónico del dueño.
     */
    val correo: String,

    /**
     * URL de la foto de perfil del dueño (opcional).
     * IMPORTANTE: Esta URL viene sin el protocolo HTTP desde el servidor.
     */
    val fotoUrl: String?,

    /**
     * Indica si el dueño está marcado como eliminado (soft delete).
     */
    val eliminado: Boolean,

    /**
     * Fecha y hora de creación del registro.
     * Formato ISO: "2025-01-17T10:30:00"
     */
    val fechaCreacion: String,

    /**
     * Fecha y hora de última modificación del registro (opcional).
     * Formato ISO: "2025-01-17T10:30:00"
     */
    val fechaModificacion: String?
) {
    /**
     * Función auxiliar que retorna el nombre completo del dueño.
     *
     * Combina primer nombre, segundo nombre (si existe), primer apellido y segundo apellido.
     *
     * @return El nombre completo del dueño
     */
    fun obtenerNombreCompleto(): String {
        return buildString {
            append(primerNombre)
            if (!segundoNombre.isNullOrBlank()) {
                append(" $segundoNombre")
            }
            append(" $primerApellido")
            append(" $segundoApellido")
        }
    }

    /**
     * Función auxiliar que retorna un nombre corto (nombre + primer apellido).
     *
     * @return Nombre corto del dueño
     */
    fun obtenerNombreCorto(): String {
        return "$primerNombre $primerApellido"
    }

    /**
     * Función auxiliar que verifica si el dueño tiene foto de perfil.
     *
     * @return true si fotoUrl no es null y no está vacía, false en caso contrario
     */
    fun tieneFotoPerfil(): Boolean {
        return !fotoUrl.isNullOrEmpty()
    }

    /**
     * Función auxiliar que retorna la URL completa de la foto con el protocolo HTTP.
     *
     * @return La URL completa con protocolo, o null si no tiene foto
     */
    fun obtenerFotoUrlCompleta(): String? {
        return if (tieneFotoPerfil()) {
            "http://$fotoUrl"
        } else {
            null
        }
    }

    /**
     * Función auxiliar que retorna el nombre a mostrar (prioriza apodo).
     *
     * @return El apodo si existe, o el nombre completo si no
     */
    fun obtenerNombreParaMostrar(): String {
        return apodo ?: obtenerNombreCompleto()
    }
}