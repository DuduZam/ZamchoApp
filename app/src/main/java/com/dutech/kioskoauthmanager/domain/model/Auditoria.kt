package com.dutech.kioskoauthmanager.domain.model

/**
 * Data class que representa un registro de auditoría en la capa de dominio.
 *
 * Esta clase es independiente de cualquier framework o tecnología específica.
 * Se usa en toda la aplicación para mostrar el historial de acciones del dueño.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DOMINIO, por lo tanto
 * no debe tener dependencias de Android, GraphQL, Proto, ni ninguna librería externa.
 *
 * Uso:
 * - Mostrar historial de acciones del dueño
 * - Auditoría de cambios en el sistema
 * - Registro de operaciones críticas
 *
 * IMPORTANTE: Los detalles vienen en formato JSON desde el backend pero aquí
 * se manejan como String para mantener flexibilidad. El ViewModel se encargará
 * de parsear y formatear de manera legible para el usuario.
 */
data class Auditoria(
    /**
     * Identificador único del registro de auditoría en la base de datos.
     */
    val idAuditoria: Int,

    /**
     * ID del usuario (dueño) que realizó la acción.
     * Puede ser null si fue una acción del sistema (ej: apertura automática de jornada).
     */
    val idUsuario: Int?,

    /**
     * Tabla que fue afectada por la acción.
     * Ejemplos: "Usuario", "Productos", "Categorias", "Ventas", "Jornadas"
     *
     * NOTA: En la BD se guarda "Duenos" pero en auditoría se abstrae a "Usuario"
     * para que sea más entendible por el dueño del negocio.
     */
    val tablaAfectada: String,

    /**
     * Acción realizada en formato legible para humanos.
     *
     * Ejemplos reales del sistema:
     * - "✏️ Actualizó perfil"
     * - "⚠️ Eliminó cuenta"
     * - "➕ Creó categoría"
     * - "✏️ Actualizó categoría"
     * - "🗑️ Eliminó categoría"
     * - "➕ Añadió producto"
     * - "✏️ Actualizó producto"
     * - "🗑️ Eliminó producto"
     * - "👁️ Mostrar producto"
     * - "🙈 Ocultar producto"
     * - "💰 Realizó venta"
     * - "✅ Venta completada"
     * - "❌ Venta cancelada"
     * - "🚀 Inició jornada"
     * - "🌙 Finalizó jornada"
     */
    val accion: String,

    /**
     * ID del registro afectado (opcional).
     * Ejemplo: si se actualizó el producto con id=5, este campo será 5.
     */
    val idRegistro: Int?,

    /**
     * Detalle de la acción en formato JSON.
     *
     * El backend envía un JSON estructurado con información adicional.
     * Este campo se parseará en el ViewModel para mostrar información legible.
     *
     * Ejemplos de estructura:
     * - Cambios en perfil: {"cambios":{"Nombre":"Juan → Pedro"},"usuario":"Pedro Gomez"}
     * - Producto creado: {"Producto":"Papas Fritas","Precio":"15.00 Bs.","Categoría":"Snacks","usuario":"Juan Perez"}
     * - Venta realizada: {"productos":"2x Papas, 1x Soda","total":"30.50 Bs.","pago":"Efectivo","usuario":"Ana Lopez"}
     */
    val detalle: String?,

    /**
     * Fecha y hora en que se realizó la acción.
     * Formato ISO: "2025-01-17T14:30:00"
     */
    val fecha: String
) {
    /**
     * Verifica si la acción fue realizada por el sistema (no por un usuario).
     * Útil para diferenciar acciones automáticas de acciones manuales.
     */
    fun esAccionDelSistema(): Boolean = idUsuario == null

    /**
     * Verifica si la acción fue realizada por un usuario específico.
     */
    fun fueRealizadaPor(idDueno: Int): Boolean = idUsuario == idDueno

    /**
     * Obtiene el emoji de la acción para mostrarlo en la UI.
     * Si la acción no tiene emoji, retorna un emoji por defecto.
     */
    fun obtenerEmoji(): String {
        return when {
            accion.contains("✏️") -> "✏️"
            accion.contains("⚠️") -> "⚠️"
            accion.contains("➕") -> "➕"
            accion.contains("🗑️") -> "🗑️"
            accion.contains("👁️") -> "👁️"
            accion.contains("🙈") -> "🙈"
            accion.contains("💰") -> "💰"
            accion.contains("✅") -> "✅"
            accion.contains("❌") -> "❌"
            accion.contains("🚀") -> "🚀"
            accion.contains("🌙") -> "🌙"
            else -> "📝" // Emoji por defecto
        }
    }

    /**
     * Obtiene el texto de la acción sin el emoji.
     * Útil para mostrar solo el texto en algunos casos.
     */
    fun obtenerTextoAccion(): String {
        return accion.replace(Regex("[\\p{So}\\p{Cn}]"), "").trim()
    }

    /**
     * Verifica si la acción es crítica (eliminación o cancelación).
     */
    fun esAccionCritica(): Boolean {
        return accion.contains("Eliminó") ||
                accion.contains("cancelada") ||
                accion.contains("⚠️") ||
                accion.contains("🗑️") ||
                accion.contains("❌")
    }

    /**
     * Verifica si la acción es de creación.
     */
    fun esCreacion(): Boolean {
        return accion.contains("➕") ||
                accion.contains("Añadió") ||
                accion.contains("Creó") ||
                accion.contains("Realizó venta") ||
                accion.contains("Inició jornada")
    }

    /**
     * Verifica si la acción es de actualización.
     */
    fun esActualizacion(): Boolean {
        return accion.contains("✏️") ||
                accion.contains("Actualizó") ||
                accion.contains("completada")
    }

    /**
     * Obtiene el nombre de la tabla de forma legible.
     * Convierte nombres técnicos a nombres amigables.
     */
    fun obtenerNombreTablaLegible(): String {
        return when (tablaAfectada.lowercase()) {
            "usuario", "duenos" -> "Perfil"
            "productos" -> "Productos"
            "categorias" -> "Categorías"
            "ventas" -> "Ventas"
            "jornadas" -> "Jornadas"
            else -> tablaAfectada
        }
    }

    /**
     * Obtiene la fecha en formato legible.
     * Convierte de "2025-01-17T14:30:00" a "17/01/2025 14:30"
     */
    fun obtenerFechaLegible(): String {
        return try {
            // Extraemos las partes de la fecha ISO
            val partes = fecha.split("T")
            if (partes.size != 2) return fecha

            val fechaParte = partes[0] // "2025-01-17"
            val horaParte = partes[1].substring(0, 5) // "14:30"

            val fechaPartes = fechaParte.split("-")
            if (fechaPartes.size != 3) return fecha

            val anio = fechaPartes[0]
            val mes = fechaPartes[1]
            val dia = fechaPartes[2]

            "$dia/$mes/$anio $horaParte"
        } catch (e: Exception) {
            fecha // Si falla el parseo, retornamos la fecha original
        }
    }

    companion object {
        /**
         * Constante que representa un registro de auditoría vacío/no seleccionado.
         */
        val AUDITORIA_VACIA = Auditoria(
            idAuditoria = 0,
            idUsuario = null,
            tablaAfectada = "",
            accion = "",
            idRegistro = null,
            detalle = null,
            fecha = ""
        )
    }
}

/**
 * Enum para los tipos de acción de auditoría (útil para filtros en UI).
 */
enum class TipoAccionAuditoria {
    TODAS,
    CREACION,
    ACTUALIZACION,
    ELIMINACION,
    SISTEMA
}

/**
 * Enum para las tablas que se pueden auditar (útil para filtros en UI).
 */
enum class TablaAuditoria {
    TODAS,
    PERFIL,
    PRODUCTOS,
    CATEGORIAS,
    VENTAS,
    JORNADAS
}