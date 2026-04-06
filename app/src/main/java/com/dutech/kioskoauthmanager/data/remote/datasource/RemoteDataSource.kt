package com.dutech.kioskoauthmanager.data.remote.datasource

import com.apollographql.apollo.ApolloClient
import com.dutech.kioskoauthmanager.data.remote.graphql.AccionesDuenoQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarDuenoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarEstadoVentaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ActualizarProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.CrearCategoriaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.CrearProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.DetallesVentaIdQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.EliminarCategoriaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.EliminarDuenoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.EliminarProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.InterruptorVisibilidadProductoMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ListarCategoriasQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ListarProductosQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ListarVentasDiaQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.LoginMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ObtenerDuenoQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ModificarCategoriaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ProximoIdProductoQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.RegistrarVentaMutation
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosAnioQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosAyerQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosHoyQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosMesQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosPersonalizableQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteProductosSemanaQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasAnioQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasAyerQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasHoyQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasMesQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasPersonalizableQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.ReporteVentasSemanaQuery
import com.dutech.kioskoauthmanager.data.remote.graphql.type.DetalleVentaInput

/**
 * DataSource remoto principal (Singleton Padre).
 *
 * Esta clase actúa como fachada que delega las operaciones a DataSources especializados.
 * Es la única clase que los Repositories deben conocer.
 *
 * Arquitectura:
 * - RemoteDataSource (Singleton Padre) ← Lo único que ven los Repositories
 *   ├── AuthDataSource (hijo interno)
 *   ├── PerfilDataSource (hijo interno)
 *   ├── CategoriaDataSource (hijo interno)
 *   ├── ProductoDataSource (hijo interno)
 *   ├── VentaDataSource (hijo interno)
 *   ├── ReportesDataSource (hijo interno)
 *   └── AuditoriaDataSource (hijo interno) FALTA**
 * Ventajas:
 * - Un solo punto de acceso (fachada)
 * - Modularización interna sin romper la API pública
 * - Fácil de testear cada módulo por separado
 * - Respeta Single Responsibility Principle
 *
 * @param apolloClient Cliente Apollo configurado (singleton)
 */
class RemoteDataSource(private val apolloClient: ApolloClient) {

    // ==================== DATA SOURCES INTERNOS ====================
    /**
     * DataSource especializado para autenticación.
     * Instanciado una sola vez y reutilizado.
     */
    private val authDataSource = AuthDataSource(apolloClient)

    /**
     * DataSource especializado para perfil del dueño.
     */
    private val perfilDataSource = PerfilDataSource(apolloClient)

    /**
     * DataSource especializado para categorías.
     */
    private val categoriaDataSource = CategoriaDataSource(apolloClient)

    /**
     * DataSource especializado para productos.
     */
    private val productoDataSource = ProductoDataSource(apolloClient)

    /**
     * DataSource especializado para ventas.
     */
    private val ventaDataSource = VentaDataSource(apolloClient)

    /**
     * DataSource especializado para reportes.
     */
    private val reporteDataSource = ReporteDataSource(apolloClient)

    /**
     * DataSource especializado para auditorias.
     */
    private val auditoriaDataSource = AuditoriaDataSource(apolloClient)


    // ==================== AUTENTICACIÓN ====================
    /**
     * Delega a AuthRemoteDataSource.
     */
    suspend fun ejecutarLogin(correo: String, contrasena: String): Result<LoginMutation.Data> {
        return authDataSource.ejecutarLogin(correo, contrasena)
    }

    // ==================== PERFIL ====================
    /**
     * Delega a PerfilDataSource.
     */
    suspend fun ejecutarObtenerDueno(idDueno: Int): Result<ObtenerDuenoQuery.Data> {
        return perfilDataSource.ejecutarObtenerDueno(idDueno)
    }

    /**
     * Delega a PerfilDataSource.
     */
    suspend fun ejecutarActualizarDueno(idDueno: Int, primerNombre: String?, segundoNombre: String?, primerApellido: String?, segundoApellido: String?, apodo: String?, contrasena: String?, fotoUrl: String?): Result<ActualizarDuenoMutation.Data> {
        return perfilDataSource.ejecutarActualizarDueno(
            idDueno, primerNombre, segundoNombre, primerApellido,
            segundoApellido, apodo, contrasena, fotoUrl
        )
    }

    /**
     * Delega a PerfilDataSource.
     */
    suspend fun ejecutarEliminarDueno(idDueno: Int): Result<EliminarDuenoMutation.Data> {
        return perfilDataSource.ejecutarEliminarDueno(idDueno)
    }

    // ======================== INVENTARIO ========================
    // ==================== CATEGORÍAS ====================
    /**
     * Delega a CategoriaDataSource.
     */
    suspend fun ejecutarListarCategorias(): Result<ListarCategoriasQuery.Data> {
        return categoriaDataSource.ejecutarListarCategorias()
    }

    /**
     * Delega a CategoriaDataSource.
     */
    suspend fun ejecutarCrearCategoria(nombre: String, idDueno: Int): Result<CrearCategoriaMutation.Data> {
        return categoriaDataSource.ejecutarCrearCategoria(nombre, idDueno)
    }

    /**
     * Delega a CategoriaDataSource.
     */
    suspend fun ejecutarModificarCategoria(nombre: String, idCategoria: Int, idDueno: Int): Result<ModificarCategoriaMutation.Data> {
        return categoriaDataSource.ejecutarModificarCategoria(nombre, idCategoria, idDueno)
    }

    /**
     * Delega a CategoriaDataSource.
     */
    suspend fun ejecutarEliminarCategoria(idCategoria: Int, idDueno: Int): Result<EliminarCategoriaMutation.Data> {
        return categoriaDataSource.ejecutarEliminarCategoria(idCategoria, idDueno)
    }

    // ==================== PRODUCTOS ====================
    /**
     * Delega a ProductoDataSource.
     */
    suspend fun ejecutarListarProductos(): Result<ListarProductosQuery.Data> {
        return productoDataSource.ejecutarListarProductos()
    }

    /**
     * Delega a ProductoDataSource.
     */
    suspend fun ejecutarProximoIdProducto(): Result<ProximoIdProductoQuery.Data> {
        return productoDataSource.ejecutarProximoIdProducto()
    }

    /**
     * Delega a ProductoDataSource.
     */
    suspend fun ejecutarCrearProducto(nombre: String, precio: Float, idCategoria: Int, idDueno: Int, fotoUrl: String?): Result<CrearProductoMutation.Data> {
        return productoDataSource.ejecutarCrearProducto(nombre, precio, idCategoria, idDueno, fotoUrl)
    }

    /**
     * Delega a ProductoDataSource.
     */
    suspend fun ejecutarActualizarProducto(idProducto: Int, idDueno: Int, nombre: String?, precio: Float?, fotoUrl: String?, idCategoria: Int?): Result<ActualizarProductoMutation.Data> {
        return productoDataSource.ejecutarActualizarProducto(
            idProducto, idDueno, nombre, precio, fotoUrl, idCategoria
        )
    }

    /**
     * Delega a ProductoDataSource.
     */
    suspend fun ejecutarInterruptorVisibilidadProducto(idProducto: Int, idDueno: Int): Result<InterruptorVisibilidadProductoMutation.Data> {
        return productoDataSource.ejecutarInterruptorVisibilidadProducto(idProducto, idDueno)
    }

    /**
     * Delega a ProductoDataSource.
     */
    suspend fun ejecutarEliminarProducto(idProducto: Int, idDueno: Int): Result<EliminarProductoMutation.Data> {
        return productoDataSource.ejecutarEliminarProducto(idProducto, idDueno)
    }

    // ==================== VENTAS ====================
    /**
     * Delega a VentaDataSource.
     */
    suspend fun ejecutarRegistrarVenta(idDueno: Int, formaPago: Boolean, productos: List<DetalleVentaInput>): Result<RegistrarVentaMutation.Data> {
        return ventaDataSource.ejecutarRegistrarVenta(idDueno, formaPago, productos)
    }

    /**
     * Delega a VentaDataSource.
     */
    suspend fun ejecutarActualizarEstadoVenta(idVenta: Int, nuevoEstado: Int, idDueno: Int?, razonCancelado: String?): Result<ActualizarEstadoVentaMutation.Data> {
        return ventaDataSource.ejecutarActualizarEstadoVenta(idVenta, nuevoEstado, idDueno, razonCancelado)
    }

    /**
     * Delega a VentaDataSource.
     */
    suspend fun ejecutarListarVentasDia(fecha: String): Result<ListarVentasDiaQuery.Data> {
        return ventaDataSource.ejecutarListarVentasDia(fecha)
    }

    /**
     * Delega a VentaDataSource.
     */
    suspend fun ejecutarDetallesVentaId(idVenta: Int): Result<DetallesVentaIdQuery.Data> {
        return ventaDataSource.ejecutarDetallesVentaId(idVenta)
    }

    // ==================== REPORTES ====================
    // ============== REPORTE PRODUCTOS ==============
    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteProductosHoy(): Result<ReporteProductosHoyQuery.Data> {
        return reporteDataSource.ejecutarReporteProductosHoy()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteProductosAyer(): Result<ReporteProductosAyerQuery.Data> {
        return reporteDataSource.ejecutarReporteProductosAyer()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteProductosSemana(): Result<ReporteProductosSemanaQuery.Data> {
        return reporteDataSource.ejecutarReporteProductosSemana()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteProductosMes(): Result<ReporteProductosMesQuery.Data> {
        return reporteDataSource.ejecutarReporteProductosMes()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteProductosAnio(): Result<ReporteProductosAnioQuery.Data> {
        return reporteDataSource.ejecutarReporteProductosAnio()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteProductosPersonalizable(fechaInicio: String, fechaFin: String): Result<ReporteProductosPersonalizableQuery.Data> {
        return reporteDataSource.ejecutarReporteProductosPersonalizable(fechaInicio, fechaFin)
    }

    // ============== REPORTE VENTAS ==============
    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteVentasHoy(): Result<ReporteVentasHoyQuery.Data> {
        return reporteDataSource.ejecutarReporteVentasHoy()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteVentasAyer(): Result<ReporteVentasAyerQuery.Data> {
        return reporteDataSource.ejecutarReporteVentasAyer()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteVentasSemana(): Result<ReporteVentasSemanaQuery.Data> {
        return reporteDataSource.ejecutarReporteVentasSemana()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteVentasMes(): Result<ReporteVentasMesQuery.Data> {
        return reporteDataSource.ejecutarReporteVentasMes()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteVentasAnio(): Result<ReporteVentasAnioQuery.Data> {
        return reporteDataSource.ejecutarReporteVentasAnio()
    }

    /**
     * Delega a ReporteDataSource.
     */
    suspend fun ejecutarReporteVentasPersonalizable(fechaInicio: String, fechaFin: String): Result<ReporteVentasPersonalizableQuery.Data> {
        return reporteDataSource.ejecutarReporteVentasPersonalizable(fechaInicio, fechaFin)
    }

    // ==================== AUDITORIA ====================
    /**
     * Delega a AuditoriaDataSource.
     */
    suspend fun ejecutarAccionesDueno(idDueno: Int): Result<AccionesDuenoQuery.Data> {
        return auditoriaDataSource.ejecutarAccionesDueno(idDueno)
    }
} // Clase RemoteDataSource