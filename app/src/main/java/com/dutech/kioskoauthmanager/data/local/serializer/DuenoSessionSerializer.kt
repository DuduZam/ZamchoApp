package com.dutech.kioskoauthmanager.data.local.serializer

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.dutech.kioskoauthmanager.data.local.proto.DuenoSessionProto
import com.google.protobuf.InvalidProtocolBufferException
import java.io.InputStream
import java.io.OutputStream

/**
 * Serializer para DataStore Proto que maneja la sesión del dueño.
 *
 * Este serializer es responsable de:
 * 1. Leer (deserializar) datos binarios de Proto desde un archivo
 * 2. Escribir (serializar) objetos DuenoSessionProto a formato binario
 * 3. Proveer un valor por defecto cuando no hay datos guardados
 *
 * DataStore usa este serializer automáticamente para manejar la persistencia.
 *
 * IMPORTANTE: Este serializer NO debe usar localStorage o sessionStorage del navegador.
 * Solo trabaja con archivos en el sistema de archivos de Android.
 */
object DuenoSessionSerializer : Serializer<DuenoSessionProto> {

    /**
     * Valor por defecto que se retorna cuando no existe ningún dato guardado.
     *
     * Este es el estado inicial de la aplicación antes de que el usuario haga login.
     * Todos los campos están vacíos y sesion_activa está en false.
     */
    override val defaultValue: DuenoSessionProto
        get() = DuenoSessionProto.getDefaultInstance()

    /**
     * Lee y deserializa los datos de Proto desde un InputStream.
     *
     * Esta función se llama automáticamente por DataStore cuando necesita
     * leer los datos guardados del archivo en disco.
     *
     * @param input El stream de entrada que contiene los datos binarios de Proto
     * @return DuenoSessionProto - El objeto deserializado con los datos de la sesión
     * @throws CorruptionException Si los datos están corruptos y no se pueden leer
     */
    override suspend fun readFrom(input: InputStream): DuenoSessionProto {
        try {
            // Usamos el métod0 parseFrom de Proto para leer los datos binarios
            // y convertirlos en un objeto DuenoSessionProto
            return DuenoSessionProto.parseFrom(input)
        } catch (exception: InvalidProtocolBufferException) {
            // Si los datos están corruptos o no son un Proto válido,
            // lanzamos una CorruptionException para que DataStore lo maneje
            throw CorruptionException("No se pueden leer los datos de la sesión.", exception)
        }
    }

    /**
     * Serializa y escribe el objeto DuenoSessionProto a un OutputStream.
     *
     * Esta función se llama automáticamente por DataStore cuando necesita
     * guardar los datos modificados al archivo en disco.
     *
     * @param t El objeto DuenoSessionProto a serializar
     * @param output El stream de salida donde se escribirán los datos binarios
     */
    override suspend fun writeTo(t: DuenoSessionProto, output: OutputStream) {
        // Usamos el método writeTo de Proto para serializar el objeto
        // a formato binario y escribirlo en el stream de salida
        t.writeTo(output)
    }
}