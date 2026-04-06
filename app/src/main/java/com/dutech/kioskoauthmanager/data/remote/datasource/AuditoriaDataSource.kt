package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.dutech.kioskoauthmanager.data.remote.graphql.AccionesDuenoQuery

/**
 * DataSource especializado para operaciones de auditoría.
 *
 * Esta clase NO es un singleton, es instanciada por RemoteDataSource.
 *
 * @param apolloClient Cliente Apollo compartido
 */
internal class AuditoriaDataSource(private val apolloClient: ApolloClient) {

    /**
     * Ejecuta la query accionesDueno en el servidor GraphQL.
     *
     * Obtiene todas las acciones realizadas por un dueño específico.
     *
     * @param idDueno ID del dueño (obligatorio)
     * @return Result<AccionesDuenoQuery.Data> - Resultado con la lista de acciones o error
     */
    suspend fun ejecutarAccionesDueno(idDueno: Int): Result<AccionesDuenoQuery.Data> {
        return try {
            val query = AccionesDuenoQuery(idDueno = idDueno)
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                val errores = response.errors?.joinToString(", ") { it.message }
                Result.failure(Exception("Error en GraphQL: $errores"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }
}