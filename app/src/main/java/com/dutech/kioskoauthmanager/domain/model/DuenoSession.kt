package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa la sesión del dueño en la capa de dominio.
 *
 * Esta clase es independiente de cualquier framework o tecnología específica.
 * Se usa en toda la aplicación para manejar los datos de la sesión del usuario.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 */
data class DuenoSession(
    /**
     * Identificador único del dueño en la base de datos.
     * Es el ID principal que se usa para todas las operaciones.
     */
    val idDueno: Int,

    /**
     * Apodo o nickname del dueño.
     * Puede ser null si el dueño no tiene apodo configurado.
     */
    val apodo: String?,

    /**
     * Correo electrónico del dueño.
     * Se usa para la autenticación y comunicación.
     */
    val correo: String,

    /**
     * URL de la foto de perfil del dueño.
     * Puede ser null si no tiene foto configurada.
     */
    val fotoUrl: String?
) {
    /**
     * Función auxiliar que retorna un nombre para mostrar en la UI.
     *
     * Prioriza el apodo si existe, de lo contrario usa el correo.
     * Esto es útil para mostrar un saludo personalizado en la aplicación.
     *
     * @return El apodo si existe, o el correo como alternativa.
     */
    fun obtenerNombreParaMostrar(): String {
        return apodo ?: correo
    }

    /**
     * Función auxiliar que verifica si el dueño tiene foto de perfil.
     *
     * @return true si fotoUrl no es null y no está vacía, false en caso contrario.
     */
    fun tieneFotoPerfil(): Boolean {
        return !fotoUrl.isNullOrEmpty()
    }

    companion object {
        /**
         * Constante que representa una sesión vacía/no autenticada.
         * Útil para estados iniciales o cuando no hay sesión activa.
         */
        val SESION_VACIA = DuenoSession(
            idDueno = 0,
            apodo = null,
            correo = "",
            fotoUrl = null
        )

        /**
         * Función auxiliar que verifica si una sesión es válida.
         * Una sesión es válida si tiene un ID mayor a 0 y un correo no vacío.
         *
         * @param session La sesión a validar
         * @return true si la sesión es válida, false en caso contrario
         */
        fun esSessionValida(session: DuenoSession): Boolean {
            return session.idDueno > 0 && session.correo.isNotEmpty()
        }
    }
}