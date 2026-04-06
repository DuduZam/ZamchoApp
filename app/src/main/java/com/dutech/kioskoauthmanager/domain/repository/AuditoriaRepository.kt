package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.Auditoria

/**
 * Interfaz del repositorio de auditoría.
 *
 * Esta interfaz define las operaciones disponibles para gestionar
 * los registros de auditoría del sistema.
 *
 * Clean Architecture: Esta interfaz pertenece a la capa de DOMINIO.
 * La implementación real está en la capa de DATA (AuditoriaRepositoryImpl).
 *
 * SOLID - Dependency Inversion Principle:
 * Los UseCases dependen de esta abstracción, no de la implementación concreta.
 * Esto permite cambiar la implementación sin afectar la lógica de negocio.
 *
 * SOLID - Interface Segregation Principle:
 * Esta interfaz solo define operaciones relacionadas con auditoría,
 * no mezcla responsabilidades de otras entidades.
 */
interface AuditoriaRepository {

    /**
     * Obtiene todas las acciones realizadas por un dueño específico.
     *
     * Este métod0 consulta el backend para obtener el historial completo
     * de acciones de un usuario en orden cronológico descendente (más recientes primero).
     *
     * Casos de uso:
     * - Mostrar historial de acciones del usuario actual
     * - Auditoría de cambios realizados
     * - Seguimiento de operaciones críticas
     *
     * @param idDueno ID del dueño del cual se quieren obtener las acciones
     * @return Result<List<Auditoria>> - Success con la lista de auditorías o Failure con error
     *
     * Posibles errores:
     * - "Error de red: ..." si hay problemas de conexión
     * - "Error en GraphQL: ..." si el servidor retorna errores
     * - "Sin datos" si la respuesta está vacía
     */
    suspend fun obtenerAccionesDueno(idDueno: Int): Result<List<Auditoria>>
}