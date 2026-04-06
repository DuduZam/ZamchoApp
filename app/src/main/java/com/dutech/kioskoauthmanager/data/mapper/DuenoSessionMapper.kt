package com.dutech.kioskoauthmanager.data.mapper

import com.dutech.kioskoauthmanager.data.local.proto.DuenoSessionProto
import com.dutech.kioskoauthmanager.data.remote.graphql.LoginMutation
import com.dutech.kioskoauthmanager.domain.model.DuenoSession

/**
 * Mapper que convierte entre diferentes representaciones de la sesión del dueño.
 *
 * Este archivo sigue el patrón de mapeo de Clean Architecture:
 * - Convierte datos de la capa de DATA (GraphQL, Proto) a la capa de DOMINIO
 * - Y viceversa cuando es necesario
 *
 * Los mappers son funciones de extensión para mayor legibilidad y facilidad de uso.
 */

// ==================== GRAPHQL A DOMINIO ====================

/**
 * Convierte la respuesta de la mutación login de GraphQL al modelo de dominio.
 *
 * Esta función de extensión toma el resultado de LoginMutation.Data.Login (generado por Apollo)
 * y lo transforma en nuestra data class DuenoSession del dominio.
 *
 * IMPORTANTE: Apollo genera la estructura LoginMutation.Data.Login, no LoginMutation.Login directamente.
 *
 * @receiver LoginMutation.Data.Login - La respuesta del servidor GraphQL
 * @return DuenoSession - El modelo de dominio con los datos mapeados
 */
fun LoginMutation.Data.Login.toDomain(): DuenoSession {
    return DuenoSession(
        // Mapeamos el id_dueno del GraphQL al idDueno de nuestro dominio
        idDueno = this.idDueno,

        // El apodo puede ser null, lo pasamos tal cual
        apodo = this.apodo,

        // El correo siempre viene del servidor (no null)
        correo = this.correo,

        // La foto_url puede ser null, la pasamos tal cual
        fotoUrl = this.fotoUrl
    )
}

// ==================== DOMINIO A PROTO ====================

/**
 * Convierte el modelo de dominio DuenoSession a DuenoSessionProto para persistencia.
 *
 * Esta función toma nuestra data class del dominio y la convierte al formato
 * Protocol Buffers para guardarla en DataStore.
 *
 * @receiver DuenoSession - El modelo de dominio
 * @return DuenoSessionProto - El objeto Proto listo para ser guardado
 */
fun DuenoSession.toProto(): DuenoSessionProto {
    return DuenoSessionProto.newBuilder()
        // Mapeamos el idDueno al campo id_dueno del proto
        .setIdDueno(this.idDueno)

        // Si el apodo no es null, lo seteamos; si es null, Proto lo dejará como string vacío
        .setApodo(this.apodo ?: "")

        // Seteamos el correo (nunca es null en el dominio)
        .setCorreo(this.correo)

        // Si fotoUrl no es null, lo seteamos; si es null, Proto lo dejará como string vacío
        .setFotoUrl(this.fotoUrl ?: "")

        // Marcamos que la sesión está activa
        .setSesionActiva(true)

        // Guardamos el timestamp actual en milisegundos (útil para validar expiración)
        .setTimestampGuardado(System.currentTimeMillis())

        // Construimos el objeto Proto
        .build()
}

// ==================== PROTO A DOMINIO ====================

/**
 * Convierte DuenoSessionProto (persistido en DataStore) al modelo de dominio.
 *
 * Esta función lee los datos guardados en DataStore Proto y los convierte
 * de vuelta a nuestra data class del dominio para usarla en la aplicación.
 *
 * @receiver DuenoSessionProto - El objeto Proto leído de DataStore
 * @return DuenoSession - El modelo de dominio con los datos recuperados
 */
fun DuenoSessionProto.toDomain(): DuenoSession {
    return DuenoSession(
        // Recuperamos el id_dueno del proto
        idDueno = this.idDueno,

        // Si el apodo está vacío (era null cuando se guardó), lo convertimos a null
        // De lo contrario, usamos el valor guardado
        apodo = this.apodo.takeIf { it.isNotEmpty() },

        // Recuperamos el correo
        correo = this.correo,

        // Si la fotoUrl está vacía (era null cuando se guardó), la convertimos a null
        // De lo contrario, usamos el valor guardado
        fotoUrl = this.fotoUrl.takeIf { it.isNotEmpty() }
    )
}

// ==================== FUNCIONES AUXILIARES ====================

/**
 * Verifica si la sesión guardada en Proto sigue siendo válida.
 *
 * Útil para validar si la sesión no ha expirado basándose en el timestamp.
 * Por ejemplo, podrías validar que no hayan pasado más de 30 días.
 *
 * @receiver DuenoSessionProto - El objeto Proto a validar
 * @param diasValidez El número de días que la sesión es válida (default: 30)
 * @return Boolean - true si la sesión sigue válida, false si expiró
 */
fun DuenoSessionProto.esSesionValida(diasValidez: Int = 30): Boolean {
    // Si la sesión no está marcada como activa, retorna false
    if (!this.sesionActiva) return false

    // Calcula cuántos milisegundos han pasado desde que se guardó
    val tiempoTranscurrido = System.currentTimeMillis() - this.timestampGuardado

    // Convierte los días de validez a milisegundos
    val milisegundosValidez = diasValidez * 24 * 60 * 60 * 1000L

    // Retorna true si no ha expirado
    return tiempoTranscurrido < milisegundosValidez
}