package com.dutech.kioskoauthmanager.domain.usecase.Auditoria

import com.dutech.kioskoauthmanager.domain.model.Auditoria
import com.dutech.kioskoauthmanager.domain.model.TablaAuditoria
import com.dutech.kioskoauthmanager.domain.model.TipoAccionAuditoria
import com.dutech.kioskoauthmanager.domain.repository.AuditoriaRepository

/**
 * Caso de uso para obtener las acciones de auditoría de un dueño.
 *
 * Este UseCase valida el ID de entrada, obtiene las acciones del repository
 * y proporciona métodos auxiliares para filtrar y procesar los datos.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener y procesar acciones de auditoría.
 *
 * @param auditoriaRepository Repository para operaciones de auditoría
 */
class ObtenerAccionesDuenoUseCase(
    private val auditoriaRepository: AuditoriaRepository
) {

    /**
     * Ejecuta la consulta para obtener todas las acciones de un dueño.
     *
     * Pasos que realiza:
     * 1. Valida que el ID del dueño sea válido
     * 2. Consulta las acciones a través del repository
     * 3. Retorna el resultado ordenado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idDueno ID del dueño (obligatorio)
     * @return Result<List<Auditoria>> - Success con las acciones o Failure con error
     */
    suspend operator fun invoke(idDueno: Int): Result<List<Auditoria>> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID del dueño sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // ==================== CONSULTA EN EL SERVIDOR ====================

        // Ejecutamos la consulta a través del repository
        val resultado = auditoriaRepository.obtenerAccionesDueno(idDueno)

        return resultado
    }

    /**
     * Filtra las acciones por tipo de acción.
     *
     * @param auditorias Lista de auditorías a filtrar
     * @param tipo Tipo de acción a filtrar
     * @return Lista filtrada
     */
    fun filtrarPorTipo(
        auditorias: List<Auditoria>,
        tipo: TipoAccionAuditoria
    ): List<Auditoria> {
        return when (tipo) {
            TipoAccionAuditoria.TODAS -> auditorias
            TipoAccionAuditoria.CREACION -> auditorias.filter { it.esCreacion() }
            TipoAccionAuditoria.ACTUALIZACION -> auditorias.filter { it.esActualizacion() }
            TipoAccionAuditoria.ELIMINACION -> auditorias.filter { it.esAccionCritica() }
            TipoAccionAuditoria.SISTEMA -> auditorias.filter { it.esAccionDelSistema() }
        }
    }

    /**
     * Filtra las acciones por tabla afectada.
     *
     * @param auditorias Lista de auditorías a filtrar
     * @param tabla Tabla a filtrar
     * @return Lista filtrada
     */
    fun filtrarPorTabla(
        auditorias: List<Auditoria>,
        tabla: TablaAuditoria
    ): List<Auditoria> {
        return when (tabla) {
            TablaAuditoria.TODAS -> auditorias
            TablaAuditoria.PERFIL -> auditorias.filter {
                it.tablaAfectada.lowercase() in listOf("usuario", "duenos")
            }
            TablaAuditoria.PRODUCTOS -> auditorias.filter {
                it.tablaAfectada.lowercase() == "productos"
            }
            TablaAuditoria.CATEGORIAS -> auditorias.filter {
                it.tablaAfectada.lowercase() == "categorias"
            }
            TablaAuditoria.VENTAS -> auditorias.filter {
                it.tablaAfectada.lowercase() == "ventas"
            }
            TablaAuditoria.JORNADAS -> auditorias.filter {
                it.tablaAfectada.lowercase() == "jornadas"
            }
        }
    }

    /**
     * Agrupa las acciones por fecha.
     *
     * @param auditorias Lista de auditorías
     * @return Mapa con fecha como clave y lista de auditorías como valor
     */
    fun agruparPorFecha(auditorias: List<Auditoria>): Map<String, List<Auditoria>> {
        return auditorias.groupBy {
            // Extraemos solo la fecha (sin hora) para agrupar
            it.fecha.split("T").firstOrNull() ?: it.fecha
        }
    }

    /**
     * Cuenta el total de acciones críticas.
     *
     * @param auditorias Lista de auditorías
     * @return Cantidad de acciones críticas
     */
    fun contarAccionesCriticas(auditorias: List<Auditoria>): Int {
        return auditorias.count { it.esAccionCritica() }
    }

    /**
     * Cuenta el total de acciones del sistema.
     *
     * @param auditorias Lista de auditorías
     * @return Cantidad de acciones del sistema
     */
    fun contarAccionesSistema(auditorias: List<Auditoria>): Int {
        return auditorias.count { it.esAccionDelSistema() }
    }

    /**
     * Obtiene las acciones más recientes.
     *
     * @param auditorias Lista de auditorías
     * @param limite Cantidad máxima de acciones a retornar
     * @return Lista con las acciones más recientes
     */
    fun obtenerRecientes(auditorias: List<Auditoria>, limite: Int = 10): List<Auditoria> {
        return auditorias.take(limite)
    }
}