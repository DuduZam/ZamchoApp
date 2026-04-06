package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.ApolloException
import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarEstadoVentaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.DetallesVentaIdQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ListarVentasDiaQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.RegistrarVentaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.type.DetalleVentaInput

/**
 * DataSource especializado para operaciones de ventas.
 *
 * Esta clase NO es un singleton, es instanciada por RemoteDataSource.
 *
 * @param apolloClient Cliente Apollo compartido
 */
internal class VentaDataSource(private val apolloClient: ApolloClient) {
    /**
     * Ejecuta la mutation registrarVenta en el servidor GraphQL.
     *
     * Registra una nueva venta con sus productos.
     *
     * @param idDueno ID del dueño que registra la venta (obligatorio)
     * @param formaPago true = Efectivo, false = QR (obligatorio)
     * @param productos Lista de productos con sus cantidades (obligatorio)
     * @return Result<RegistrarVentaMutation.Data> - Resultado con la venta creada o error
     */
    suspend fun ejecutarRegistrarVenta(
        idDueno: Int,
        formaPago: Boolean,
        productos: List<DetalleVentaInput>
    ): Result<RegistrarVentaMutation.Data> {
        return try {
            val mutation = RegistrarVentaMutation(
                idDueno = idDueno,
                formaPago = formaPago,
                productos = productos
            )
            val response = apolloClient.mutation(mutation).execute()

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

    /**
     * Ejecuta la mutation actualizarEstadoVenta en el servidor GraphQL.
     *
     * Actualiza el estado de una venta existente.
     *
     * @param idVenta ID de la venta a actualizar (obligatorio)
     * @param nuevoEstado Nuevo estado de la venta (obligatorio)
     * @param idDueno ID del dueño que actualiza (opcional)
     * @param razonCancelado Razón de cancelación (opcional)
     * @return Result<ActualizarEstadoVentaMutation.Data> - Resultado con la venta actualizada o error
     */
    suspend fun ejecutarActualizarEstadoVenta(
        idVenta: Int,
        nuevoEstado: Int,
        idDueno: Int?,
        razonCancelado: String?
    ): Result<ActualizarEstadoVentaMutation.Data> {
        return try {
            val mutation = ActualizarEstadoVentaMutation(
                idVenta = idVenta,
                nuevoEstado = nuevoEstado,
                idDueno = Optional.presentIfNotNull(idDueno),
                razonCancelado = Optional.presentIfNotNull(razonCancelado)
            )
            val response = apolloClient.mutation(mutation).execute()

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

    /**
     * Ejecuta la query listarVentasDia en el servidor GraphQL.
     *
     * Obtiene todas las ventas de un día específico.
     *
     * @param fecha Fecha en formato "YYYY-MM-DD" (obligatorio)
     * @return Result<ListarVentasDiaQuery.Data> - Resultado con la lista de ventas o error
     */
    suspend fun ejecutarListarVentasDia(fecha: String): Result<ListarVentasDiaQuery.Data> {
        return try {
            // Convertimos el String a LocalDate para el tipo Date de GraphQL
            val query = ListarVentasDiaQuery(fecha = fecha)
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

    /**
     * Ejecuta la query detallesVentaId en el servidor GraphQL.
     *
     * Obtiene los detalles (productos) de una venta específica.
     *
     * @param idVenta ID de la venta (obligatorio)
     * @return Result<DetallesVentaIdQuery.Data> - Resultado con los detalles o error
     */
    suspend fun ejecutarDetallesVentaId(idVenta: Int): Result<DetallesVentaIdQuery.Data> {
        return try {
            val query = DetallesVentaIdQuery(idVenta = idVenta)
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
}// VentaRemoteDataSource