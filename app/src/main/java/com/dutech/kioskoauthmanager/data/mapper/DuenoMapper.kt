package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarDuenoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ObtenerDuenoQuery
import com.dutech.kioskoauthmanager.domain.model.Dueno

/**
 * Mapper que convierte la respuesta de obtenerDueno de GraphQL al modelo de dominio.
 *
 * Este mapper transforma los datos obtenidos de Apollo GraphQL al modelo puro
 * de dominio sin dependencias externas.
 */

/**
 * Convierte la respuesta de la query obtenerDueno al modelo de dominio Dueno.
 *
 * Apollo genera las clases con esta estructura:
 * ObtenerDuenoQuery (la query) -> Data (el wrapper) -> ObtenerDueno (los datos reales)
 *
 * @receiver ObtenerDuenoQuery.ObtenerDueno - La respuesta del servidor GraphQL
 * @return Dueno - El modelo de dominio con los datos mapeados
 */
fun ObtenerDuenoQuery.Data.ObtenerDueno.toDomain(): Dueno {
    return Dueno(
        // Mapeamos el id_dueno del GraphQL al idDueno del dominio
        idDueno = this.idDueno,

        // Mapeamos el primer_nombre al formato camelCase
        primerNombre = this.primerNombre,

        // Mapeamos el segundo_nombre (puede ser null)
        segundoNombre = this.segundoNombre,

        // Mapeamos el primer_apellido
        primerApellido = this.primerApellido,

        // Mapeamos el segundo_apellido
        segundoApellido = this.segundoApellido,

        // Mapeamos el apodo (puede ser null)
        apodo = this.apodo,

        // Mapeamos el correo
        correo = this.correo,

        // Mapeamos la foto_url (puede ser null)
        fotoUrl = this.fotoUrl,

        // Mapeamos el campo eliminado
        eliminado = this.eliminado,

        // Mapeamos la fecha_creacion (viene como String del scalar DateTime)
        fechaCreacion = this.fechaCreacion.toString(),

        // Mapeamos la fecha_modificacion (puede ser null)
        fechaModificacion = this.fechaModificacion?.toString()
    )
}

/**
 * Convierte la respuesta de la mutation actualizarDueno al modelo de dominio Dueno.
 *
 * Apollo genera las clases con esta estructura:
 * ActualizarDuenoMutation (la mutation) -> Data (el wrapper) -> ActualizarDueno (los datos)
 *
 * Nota: La mutation solo retorna los campos actualizados más el correo.
 * Los campos eliminado y fechaCreacion no vienen en la respuesta,
 * por lo que se usan valores por defecto.
 *
 * @receiver ActualizarDuenoMutation.Data.ActualizarDueno - La respuesta del servidor
 * @return Dueno - El modelo de dominio con los datos actualizados
 */
fun ActualizarDuenoMutation.Data.ActualizarDueno.toDomain(): Dueno {
    return Dueno(
        // Mapeamos el id_dueno del GraphQL al idDueno del dominio
        idDueno = this.idDueno,

        // Mapeamos el primer_nombre al formato camelCase
        primerNombre = this.primerNombre,

        // Mapeamos el segundo_nombre (puede ser null)
        segundoNombre = this.segundoNombre,

        // Mapeamos el primer_apellido
        primerApellido = this.primerApellido,

        // Mapeamos el segundo_apellido
        segundoApellido = this.segundoApellido,

        // Mapeamos el apodo (puede ser null)
        apodo = this.apodo,

        // Mapeamos el correo
        correo = this.correo,

        // Mapeamos la foto_url (puede ser null)
        fotoUrl = this.fotoUrl,

        // Mapeamos el campo eliminado
        eliminado = false,

        // Mapeamos la fecha_creacion (viene como String del scalar DateTime)
        fechaCreacion = "",

        // Mapeamos la fecha_modificacion (puede ser null)
        fechaModificacion = this.fechaModificacion?.toString()
    )
}