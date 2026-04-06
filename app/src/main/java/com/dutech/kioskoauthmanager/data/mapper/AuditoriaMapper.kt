package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.AccionesDuenoQuery
import com.dutech.kioskoauthmanager.domain.model.Auditoria

/**
 * Mapper que convierte entre diferentes representaciones de Auditoría.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL) a la capa de DOMINIO
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== ACCIONES DEL DUEÑO ====================

/**
 * Convierte la respuesta de accionesDueno al modelo de dominio.
 *
 * Apollo genera: AccionesDuenoQuery -> Data -> AccionesDueno (lista) -> Auditoria (item)
 *
 * IMPORTANTE: El campo idUsuario puede ser null porque hay acciones del sistema
 * (como la apertura automática de jornada) que no tienen un usuario asociado.
 *
 * @receiver AccionesDuenoQuery.AccionesDueno - Item de la lista de auditoría
 * @return Auditoria - El modelo de dominio
 */
fun AccionesDuenoQuery.Data.AccionesDueno.toDomain(): Auditoria {
    return Auditoria(
        idAuditoria = this.idAuditoria,
        idUsuario = this.idUsuario,
        tablaAfectada = this.tablaAfectada,
        accion = this.accion,
        idRegistro = this.idRegistro,
        detalle = this.detalle,
        fecha = this.fecha.toString()
    )
}