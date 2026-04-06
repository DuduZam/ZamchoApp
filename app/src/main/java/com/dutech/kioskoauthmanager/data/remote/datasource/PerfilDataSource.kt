package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.ApolloException
import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarDuenoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.EliminarDuenoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ObtenerDuenoQuery

/**
 * DataSource remoto para operaciones de perfil del dueño.
 *
 * Esta clase maneja exclusivamente las peticiones GraphQL relacionadas
 * con la gestión del perfil del dueño (obtener, actualizar, eliminar).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Es responsable de comunicarse con el servidor GraphQL.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de operaciones de perfil del dueño.
 *
 * @param apolloClient Cliente Apollo configurado para hacer peticiones GraphQL
 */
internal class PerfilDataSource(private val apolloClient: ApolloClient) {

    /**
     * Ejecuta la query obtenerDueno en el servidor GraphQL.
     *
     * Esta función consulta los datos completos de un dueño por su ID,
     * obteniendo toda la información del perfil desde el servidor.
     *
     * Flujo de la función:
     * 1. Crea la query ObtenerDuenoQuery con el ID del dueño
     * 2. Ejecuta la query con Apollo Client
     * 3. Verifica si hay errores de GraphQL en la respuesta
     * 4. Retorna Result.success si tod0 está bien, Result.failure si hay errores
     *
     * La función es suspend, por lo que debe llamarse desde una coroutine.
     * Puede lanzar excepciones si hay errores de red o del servidor.
     *
     * @param idDueno El ID del dueño a consultar
     * @return Result<ObtenerDuenoQuery.Data> - Resultado que contiene los datos o un error
     */
    suspend fun ejecutarObtenerDueno(idDueno: Int): Result<ObtenerDuenoQuery.Data> {
        return try {
            // Creamos la query con el parámetro de entrada
            val query = ObtenerDuenoQuery(idDueno = idDueno)

            // Ejecutamos la query con Apollo Client
            val response = apolloClient.query(query).execute()

            // Verificamos si la respuesta tiene errores de GraphQL
            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                // Si los datos están presentes, retornamos éxito
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            // ApolloException: errores de red, timeout, parsing, etc.
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    /**
     * Ejecuta la mutation actualizarDueno en el servidor GraphQL.
     *
     * Esta función actualiza los datos del dueño en el servidor.
     * Solo los campos que se pasen como parámetro (no null) serán actualizados.
     * Los campos null se ignoran y mantienen su valor actual en el servidor.
     *
     * Flujo de la función:
     * 1. Crea la mutation ActualizarDuenoMutation con los parámetros opcionales
     * 2. Usa Optional.presentIfNotNull() para enviar solo los campos a actualizar
     * 3. Ejecuta la mutation con Apollo Client
     * 4. Verifica si hay errores de GraphQL en la respuesta
     * 5. Retorna Result.success con los datos actualizados o Result.failure si hay error
     *
     * @param idDueno El ID del dueño a actualizar (obligatorio)
     * @param primerNombre Nuevo primer nombre (opcional, null = no actualizar)
     * @param segundoNombre Nuevo segundo nombre (opcional, null = no actualizar)
     * @param primerApellido Nuevo primer apellido (opcional, null = no actualizar)
     * @param segundoApellido Nuevo segundo apellido (opcional, null = no actualizar)
     * @param apodo Nuevo apodo (opcional, null = no actualizar)
     * @param contrasena Nueva contraseña (opcional, null = no actualizar)
     * @param fotoUrl Nueva URL de foto (opcional, null = no actualizar)
     * @return Result<ActualizarDuenoMutation.Data> - Resultado con los datos actualizados o error
     */
    suspend fun ejecutarActualizarDueno(
        idDueno: Int,
        primerNombre: String?,
        segundoNombre: String?,
        primerApellido: String?,
        segundoApellido: String?,
        apodo: String?,
        contrasena: String?,
        fotoUrl: String?
    ): Result<ActualizarDuenoMutation.Data> {
        return try {
            // Creamos la mutación con los parámetros de entrada
            val mutation = ActualizarDuenoMutation(
                idDueno = idDueno,
                primerNombre = Optional.presentIfNotNull(primerNombre),
                segundoNombre = Optional.presentIfNotNull(segundoNombre),
                primerApellido = Optional.presentIfNotNull(primerApellido),
                segundoApellido = Optional.presentIfNotNull(segundoApellido),
                apodo = Optional.presentIfNotNull(apodo),
                contrasena = Optional.presentIfNotNull(contrasena),
                fotoUrl = Optional.presentIfNotNull(fotoUrl)
            )

            // Ejecutamos la mutación con Apollo Client
            // .execute() es una función suspend que hace la petición HTTP
            val response: ApolloResponse<ActualizarDuenoMutation.Data> = apolloClient
                .mutation(mutation)
                .execute()

            // Verificamos si la respuesta tiene errores de GraphQL
            if (response.hasErrors()) {
                // Si hay errores de GraphQL, los convertimos en un mensaje
                val errores = response.errors?.joinToString(", ") { it.message }
                return Result.failure(
                    Exception("Error en GraphQL: $errores")
                )
            }

            // Verificamos si los datos están presentes
            val data = response.data
            if (data != null) {
                // Si tod0 está bien, retornamos éxito con los datos
                Result.success(data)
            } else {
                // Si no hay datos, retornamos un error
                Result.failure(
                    Exception("La respuesta del servidor no contiene datos")
                )
            }

        } catch (e: ApolloException) {
            // ApolloException: errores de red, timeout, parsing, etc.
            Result.failure(
                Exception("Error de red: ${e.message}", e)
            )
        } catch (e: Exception) {
            // Cualquier otra excepción inesperada
            Result.failure(
                Exception("Error inesperado: ${e.message}", e)
            )
        }
    }

    /**
     * Ejecuta la mutación eliminarDueno en el servidor GraphQL.
     *
     * Esta función es responsable de eliminar logicamente a un dueño de la base de datos
     * a través de una petición de mutación GraphQL.
     *
     * Flujo de la función:
     * 1. Crea la mutación EliminarDuenoMutation con el ID del dueño.
     * 2. Ejecuta la mutación con Apollo Client.
     * 3. Verifica si hay errores de GraphQL en la respuesta.
     * 4. Retorna Result.success si la eliminación fue exitosa, o Result.failure si hay errores.
     *
     * La función es `suspend`, por lo que debe llamarse desde una coroutine.
     * Puede lanzar `ApolloException` o `Exception` envueltas en `Result.failure`.
     *
     * @param idDueno El ID del dueño que se desea eliminar (obligatorio)
     * @return Result<EliminarDuenoMutation.Data> - Resultado que indica el éxito o el error de la operación.
     */
    suspend fun ejecutarEliminarDueno(idDueno: Int): Result<EliminarDuenoMutation.Data> {
        return try {
            // Creamos la mutación con los parámetros de entrada
            val mutation = EliminarDuenoMutation(idDueno = idDueno)

            // Ejecutamos la mutación con Apollo Client
            // .execute() es una función suspend que hace la petición HTTP
            val response: ApolloResponse<EliminarDuenoMutation.Data> = apolloClient
                .mutation(mutation)
                .execute()

            // Verificamos si la respuesta tiene errores de GraphQL
            if (response.hasErrors()) {
                // Si hay errores de GraphQL, los convertimos en un mensaje
                val errores = response.errors?.joinToString(", ") { it.message }
                return Result.failure(
                    Exception("Error en GraphQL: $errores")
                )
            }

            // Verificamos si los datos están presentes
            val data = response.data
            if (data != null) {
                // Si tod0 está bien, retornamos éxito con los datos
                Result.success(data)
            } else {
                // Si no hay datos, retornamos un error
                Result.failure(
                    Exception("La respuesta del servidor no contiene datos")
                )
            }

        } catch (e: ApolloException) {
            // ApolloException: errores de red, timeout, parsing, etc.
            Result.failure(
                Exception("Error de red: ${e.message}", e)
            )
        } catch (e: Exception) {
            // Cualquier otra excepción inesperada
            Result.failure(
                Exception("Error inesperado: ${e.message}", e)
            )
        }
    }
}// PerfilRemoteDataSource