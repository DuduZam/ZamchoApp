package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.exception.ApolloException
import com.dutech.kioskoauthmanager.data.remote.graphql.LoginMutation

/**
 * DataSource especializado para operaciones de autenticación.
 *
 * Esta clase NO es un singleton, es instanciada por RemoteDataSource.
 * Solo maneja operaciones de login.
 *
 * @param apolloClient Cliente Apollo compartido
 */
internal class AuthDataSource(private val apolloClient: ApolloClient) {

    /**
     * Ejecuta la mutación de login en el servidor GraphQL.
     */
    suspend fun ejecutarLogin(correo: String, contrasena: String): Result<LoginMutation.Data> {
        return try {
            val mutation = LoginMutation(correo = correo, contrasena = contrasena)
            val response: ApolloResponse<LoginMutation.Data> = apolloClient
                .mutation(mutation)
                .execute()

            if (response.hasErrors()) {
                val errores = response.errors?.joinToString(", ") { it.message }
                return Result.failure(Exception("Error en GraphQL: $errores"))
            }

            val data = response.data
            if (data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception("La respuesta del servidor no contiene datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        } catch (e: Exception) {
            Result.failure(Exception("Error inesperado: ${e.message}", e))
        }
    }
}