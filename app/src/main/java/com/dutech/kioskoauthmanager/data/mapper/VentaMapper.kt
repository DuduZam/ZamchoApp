package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarEstadoVentaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.RegistrarVentaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ListarVentasDiaQuery
import com.dutech.kioskoauthmanager.domain.model.Venta

/**
 * Mapper que convierte entre diferentes representaciones de Venta.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL) a la capa de DOMINIO
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== REGISTRAR VENTA ====================

/**
 * Convierte la respuesta de registrarVenta al modelo de dominio.
 *
 * Apollo genera: RegistrarVentaMutation -> Data -> RegistrarVenta
 *
 * @receiver RegistrarVentaMutation.Data.RegistrarVenta - La respuesta del servidor
 * @return Venta - El modelo de dominio con la venta creada
 */
fun RegistrarVentaMutation.Data.RegistrarVenta.toDomain(): Venta {
    return Venta(
        idVenta = this.idVenta,
        idDueno = this.idDueno,
        idJornada = this.idJornada,
        fechaVenta = this.fechaVenta.toString(),
        horaVenta = this.horaVenta.toString(),
        estado = this.estado,
        formaPago = this.formaPago,
        total = this.total.toFloat(),
        razonCancelado = this.razonCancelado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

// ==================== ACTUALIZAR ESTADO VENTA ====================

/**
 * Convierte la respuesta de actualizarEstadoVenta al modelo de dominio.
 *
 * Apollo genera: ActualizarEstadoVentaMutation -> Data -> ActualizarEstadoVenta
 *
 * @receiver ActualizarEstadoVentaMutation.Data.ActualizarEstadoVenta - La respuesta del servidor
 * @return Venta - El modelo de dominio con la venta actualizada
 */
fun ActualizarEstadoVentaMutation.Data.ActualizarEstadoVenta.toDomain(): Venta {
    return Venta(
        idVenta = this.idVenta,
        idDueno = this.idDueno,
        idJornada = this.idJornada,
        fechaVenta = this.fechaVenta.toString(),
        horaVenta = this.horaVenta.toString(),
        estado = this.estado,
        formaPago = this.formaPago,
        total = this.total.toFloat(),
        razonCancelado = this.razonCancelado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

// ==================== LISTAR VENTAS DÍA ====================

/**
 * Convierte la respuesta de listarVentasDia al modelo de dominio.
 *
 * Apollo genera: ListarVentasDiaQuery -> Data -> ListarVentasDia (lista) -> Venta (item)
 *
 * @receiver ListarVentasDiaQuery.ListarVentasDia - Item de la lista
 * @return Venta - El modelo de dominio
 */
fun ListarVentasDiaQuery.Data.ListarVentasDium.toDomain(): Venta {
    return Venta(
        idVenta = this.idVenta,
        idDueno = this.idDueno,
        idJornada = this.idJornada,
        fechaVenta = this.fechaVenta.toString(),
        horaVenta = this.horaVenta.toString(),
        estado = this.estado,
        formaPago = this.formaPago,
        total = this.total.toFloat(),
        razonCancelado = this.razonCancelado,
        fechaCreacion = this.fechaCreacion.toString(),
        fechaModificacion = this.fechaModificacion?.toString()
    )
}