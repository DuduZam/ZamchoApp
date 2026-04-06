package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.domain.model.Dueno
import com.dutech.kioskoauthmanager.domain.repository.PerfilRepository

/**
 * Implementación del repositorio de perfil.
 *
 * Esta clase implementa la interfaz PerfilRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos remota (GraphQL).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource remoto y convierte los datos usando mappers.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de comunicarse con el servidor para operaciones de perfil.
 * NO maneja autenticación (eso es AutenticacionRepository).
 * NO persiste datos localmente (eso es SessionRepository).
 *
 * @param remoteDataSource Fuente de datos remota (Apollo) inyectada
 */
class PerfilRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : PerfilRepository {

    /**
     * Obtiene los datos completos del dueño desde el servidor.
     *
     * Flujo de la función:
     * 1. Llama al RemoteDataSource para ejecutar la query obtenerDueno
     * 2. Si es exitoso, transforma ObtenerDuenoQuery.Data.ObtenerDueno a Dueno
     * 3. Retorna Result<Dueno> para que el UseCase/ViewModel lo maneje
     *
     * @param idDueno El ID del dueño a consultar
     * @return Result<Dueno> - Success con los datos o Failure con error
     */
    override suspend fun obtenerDueno(idDueno: Int): Result<Dueno> {
        // Ejecutamos la query a través del RemoteDataSource
        val resultado = remoteDataSource.ejecutarObtenerDueno(idDueno)

        // Verificamos si la petición al servidor fue exitosa
        return when {
            resultado.isSuccess -> {
                // Obtenemos los datos de la respuesta
                val data = resultado.getOrNull()

                if (data != null) {
                    // Extraemos el objeto obtenerDueno de la respuesta
                    val duenoData = data.obtenerDueno

                    if (duenoData != null) {
                        // Convertimos ObtenerDuenoQuery.Data.ObtenerDueno a Dueno usando el mapper
                        val dueno = duenoData.toDomain()

                        // Retornamos éxito con el objeto Dueno convertido
                        Result.success(dueno)
                    } else {
                        // Si obtenerDueno es null (no se encontró el dueño)
                        Result.failure(
                            Exception("No se encontró el dueño con ID: $idDueno")
                        )
                    }
                } else {
                    // Caso poco probable: resultado exitoso pero sin datos
                    Result.failure(
                        Exception("La respuesta del servidor no contiene datos")
                    )
                }
            }
            resultado.isFailure -> {
                // Si hubo un error, lo propagamos
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener el dueño")

                Result.failure(exception)
            }
            else -> {
                // Caso por defecto (no debería llegar aquí)
                Result.failure(
                    Exception("Estado inesperado en la respuesta del servidor")
                )
            }
        }
    }

    /**
     * Actualiza los datos del dueño en el servidor.
     *
     * Esta función ejecuta la mutation actualizarDueno y retorna el objeto
     * Dueno actualizado con los cambios aplicados.
     *
     * Solo los campos que se pasen como parámetro (no null) serán actualizados.
     * Los campos null se ignoran y mantienen su valor actual.
     *
     * Flujo:
     * 1. Llama al RemoteDataSource para ejecutar la mutation
     * 2. Si es exitoso, transforma la respuesta GraphQL a modelo de dominio
     * 3. Retorna Result<Dueno> para que el UseCase lo maneje
     *
     * @param idDueno El ID del dueño a actualizar (obligatorio)
     * @param primerNombre Nuevo primer nombre (opcional, null = no actualizar)
     * @param segundoNombre Nuevo segundo nombre (opcional, null = no actualizar)
     * @param primerApellido Nuevo primer apellido (opcional, null = no actualizar)
     * @param segundoApellido Nuevo segundo apellido (opcional, null = no actualizar)
     * @param apodo Nuevo apodo (opcional, null = no actualizar)
     * @param contrasena Nueva contraseña (opcional, null = no actualizar)
     * @param fotoUrl Nueva URL de foto (opcional)
     * @return Result<Dueno> - Success con los datos actualizados o Failure con error
     */
    override suspend fun actualizarDueno(
        idDueno: Int,
        primerNombre: String?,
        segundoNombre: String?,
        primerApellido: String?,
        segundoApellido: String?,
        apodo: String?,
        contrasena: String?,
        fotoUrl: String?
    ): Result<Dueno> {
        // Ejecutamos la mutación de actualizarDueno a través del RemoteDataSource
        val resultado = remoteDataSource.ejecutarActualizarDueno(
            idDueno = idDueno,
            primerNombre = primerNombre,
            segundoNombre = segundoNombre,
            primerApellido = primerApellido,
            segundoApellido = segundoApellido,
            apodo = apodo,
            contrasena = contrasena,
            fotoUrl = fotoUrl
        )

        // Verificamos si la petición al servidor fue exitosa
        return when {
            resultado.isSuccess -> {
                // Obtenemos los datos de la respuesta
                val data = resultado.getOrNull()

                if (data != null) {
                    // Extraemos el objeto actualizarDueno de la respuesta
                    val dataActualizarDuenoData = data.actualizarDueno

                    // Convertimos ActualizarDuenoMutation.Data.ActualizarDueno a Dueno usando el mapper
                    val DuenotoDomain = dataActualizarDuenoData.toDomain()

                    // Retornamos éxito con el objeto Dueno convertido
                    Result.success(DuenotoDomain)
                } else {
                    // Caso poco probable: resultado exitoso pero sin datos
                    Result.failure(
                        Exception("La respuesta del servidor no contiene datos")
                    )
                }
            }
            resultado.isFailure -> {
                // Si hubo un error, lo propagamos
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al actualizar")

                Result.failure(exception)
            }
            else -> {
                // Caso por defecto (no debería llegar aquí)
                Result.failure(
                    Exception("Estado inesperado en la respuesta del servidor")
                )
            }
        }
    }

    /**
     * Elimina logicamente al dueño en el servidor.
     *
     * Implementa la lógica de eliminación, mapeando la respuesta de Apollo (Data)
     * a un Result<Boolean> más limpio para la capa de Dominio.
     *
     * @param idDueno El ID del dueño a eliminar
     * @return Result<Boolean> - Success si se eliminó correctamente, Failure con error
     */
    override suspend fun eliminarDueno(idDueno: Int): Result<Boolean> {

        // Ejecutamos la mutación de eliminarDueno a través del RemoteDataSource
        val resultado = remoteDataSource.ejecutarEliminarDueno(idDueno = idDueno).map{
            it.eliminarDueno
        }
        return resultado
        // Verificamos si la petición al servidor fue exitosa
//    return when {
//        resultado.isSuccess -> {
//            // Obtenemos los datos de la respuesta
//            val data = resultado.getOrNull()
//
//            if (data != null) {
//                // Extraemos el objeto eliminarDueno de la respuesta
//                val BoleanoRespuesta = data.eliminarDueno
//
//                // Retornamos éxito con el objeto Boolean
//                Result.success(BoleanoRespuesta)
//            } else {
//                // Caso poco probable: resultado exitoso pero sin datos
//                Result.failure(
//                    Exception("La respuesta del servidor no contiene datos")
//                )
//            }
//        }
//        resultado.isFailure -> {
//            // Si hubo un error, lo propagamos
//            val exception = resultado.exceptionOrNull()
//                ?: Exception("Error desconocido al actualizar")
//
//            Result.failure(exception)
//        }
//        else -> {
//            // Caso por defecto (no debería llegar aquí)
//            Result.failure(
//                Exception("Estado inesperado en la respuesta del servidor")
//            )
//        }
//    }
    }
}