package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.dutech.kioskoauthmanager.data.remote.graphql.*

/**
 * DataSource especializado para operaciones de reportes.
 *
 * Esta clase NO es un singleton, es instanciada por RemoteDataSource.
 * Maneja todos los reportes de productos y ventas.
 *
 * @param apolloClient Cliente Apollo compartido
 */
internal class ReporteDataSource(private val apolloClient: ApolloClient) {

    // ==================== REPORTES DE PRODUCTOS ====================
    suspend fun ejecutarReporteProductosHoy(): Result<ReporteProductosHoyQuery.Data> {
        return try {
            val query = ReporteProductosHoyQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteProductosAyer(): Result<ReporteProductosAyerQuery.Data> {
        return try {
            val query = ReporteProductosAyerQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteProductosSemana(): Result<ReporteProductosSemanaQuery.Data> {
        return try {
            val query = ReporteProductosSemanaQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteProductosMes(): Result<ReporteProductosMesQuery.Data> {
        return try {
            val query = ReporteProductosMesQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteProductosAnio(): Result<ReporteProductosAnioQuery.Data> {
        return try {
            val query = ReporteProductosAnioQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteProductosPersonalizable(fechaInicio: String, fechaFin: String): Result<ReporteProductosPersonalizableQuery.Data> {
        return try {
            val query = ReporteProductosPersonalizableQuery(
                fechaInicio = fechaInicio,
                fechaFin = fechaFin
            )
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    // ==================== REPORTES DE VENTAS ====================

    suspend fun ejecutarReporteVentasHoy(): Result<ReporteVentasHoyQuery.Data> {
        return try {
            val query = ReporteVentasHoyQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteVentasAyer(): Result<ReporteVentasAyerQuery.Data> {
        return try {
            val query = ReporteVentasAyerQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteVentasSemana(): Result<ReporteVentasSemanaQuery.Data> {
        return try {
            val query = ReporteVentasSemanaQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteVentasMes(): Result<ReporteVentasMesQuery.Data> {
        return try {
            val query = ReporteVentasMesQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteVentasAnio(): Result<ReporteVentasAnioQuery.Data> {
        return try {
            val query = ReporteVentasAnioQuery()
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }

    suspend fun ejecutarReporteVentasPersonalizable(
        fechaInicio: String,
        fechaFin: String
    ): Result<ReporteVentasPersonalizableQuery.Data> {
        return try {
            val query = ReporteVentasPersonalizableQuery(
                fechaInicio = fechaInicio,
                fechaFin = fechaFin
            )
            val response = apolloClient.query(query).execute()

            if (response.hasErrors()) {
                Result.failure(Exception("Error en GraphQL"))
            } else {
                response.data?.let { Result.success(it) }
                    ?: Result.failure(Exception("Sin datos"))
            }
        } catch (e: ApolloException) {
            Result.failure(Exception("Error de red: ${e.message}", e))
        }
    }
}