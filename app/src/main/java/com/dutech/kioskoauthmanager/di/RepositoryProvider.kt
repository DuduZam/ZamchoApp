package com.dutech.kioskoauthmanager.di

import android.content.Context
import com.dutech.kioskoauthmanager.data.local.datasource.LocalDataSource
import com.dutech.kioskoauthmanager.data.remote.client.ApolloClientProvider
import com.dutech.kioskoauthmanager.data.remote.client.RetrofitClient.imageApi
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.data.repository.AuditoriaRepositoryImpl
import com.dutech.kioskoauthmanager.data.repository.AutenticacionRepositoryImpl
import com.dutech.kioskoauthmanager.data.repository.PerfilRepositoryImpl
import com.dutech.kioskoauthmanager.data.repository.SessionRepositoryImpl
import com.dutech.kioskoauthmanager.domain.repository.AutenticacionRepository
import com.dutech.kioskoauthmanager.domain.repository.PerfilRepository
import com.dutech.kioskoauthmanager.domain.repository.SessionRepository

import com.dutech.kioskoauthmanager.data.repository.CategoriaRepositoryImpl
import com.dutech.kioskoauthmanager.data.repository.ImageRepositoryImpl         // Importa la nueva implementación
import com.dutech.kioskoauthmanager.data.repository.ProductoRepositoryImpl
import com.dutech.kioskoauthmanager.data.repository.ReporteRepositoryImpl
import com.dutech.kioskoauthmanager.data.repository.VentaRepositoryImpl
import com.dutech.kioskoauthmanager.domain.repository.AuditoriaRepository
import com.dutech.kioskoauthmanager.domain.repository.CategoriaRepository
import com.dutech.kioskoauthmanager.domain.repository.ImageRepository
import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository
import com.dutech.kioskoauthmanager.domain.repository.ReporteRepository
import com.dutech.kioskoauthmanager.domain.repository.VentaRepository
import com.dutech.kioskoauthmanager.domain.usecase.Auditoria.ObtenerAccionesDuenoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ActualizarDuenoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.EliminarDuenoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObtenerDuenoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.CrearCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.EliminarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ListarCategoriasUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ModificarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ActualizarProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.CrearProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.EliminarProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.InterruptorVisibilidadProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ListarProductosUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ObtenerProximoIdProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.ObtenerReporteProductosAnioUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.ObtenerReporteProductosAyerUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.ObtenerReporteProductosHoyUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.ObtenerReporteProductosMesUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.ObtenerReporteProductosPersonalizableUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.ObtenerReporteProductosSemanaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.ObtenerReporteVentasAyerUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.ObtenerReporteVentasHoyUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.ObtenerReporteVentasSemanaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.ObtenerReporteVentasMesUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.ObtenerReporteVentasAnioUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.ObtenerReporteVentasPersonalizableUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ActualizarEstadoVentaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ListarVentasDiaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ObtenerDetallesVentaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.RegistrarVentaUseCase
import com.dutech.kioskoauthmanager.presentation.Auditoria.AuditoriaViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CategoriaViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Inventario.Producto.ProductoViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Reporte.ReporteProductoViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Reporte.ReporteVentasViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Venta.VentaViewModelFactory
import com.dutech.kioskoauthmanager.presentation.perfil.deleteprofile.DeleteProfileViewModelFactory
import com.dutech.kioskoauthmanager.presentation.perfil.editprofile.EditProfileViewModelFactory
import com.dutech.kioskoauthmanager.presentation.perfil.profile.ProfileViewModelFactory

// Importaciones necesarias para Retrofit
// Importamos el adaptador de kotlinx (de la librería que debes agregar)
import okhttp3.OkHttpClient

/**
 * Proveedor de repositorios para inyección manual de dependencias.
 *
 * Como NO estamos usando Koin u otra librería de DI, este objeto actúa como
 * un contenedor de dependencias simple (Service Locator pattern).
 *
 * Este proveedor:
 * 1. Crea instancias únicas de DataSources (singleton)
 * 2. Crea instancias de Repositories inyectando las dependencias necesarias
 * 3. Provee acceso centralizado a todos los repositorios de la app
 *
 * IMPORTANTE: Todas las instancias se crean de forma lazy (solo cuando se necesitan).
 *
 * @param context Contexto de Android necesario para crear DataSources
 */
class RepositoryProvider private constructor(context: Context) {

    /**
     * Contexto de aplicación (no de Activity para evitar memory leaks).
     */
    private val appContext = context.applicationContext

    // ==================== DATA SOURCES ====================
    /**
     * DataSource local (DataStore Proto) - Singleton lazy.
     *
     * Se crea solo una vez y se reutiliza en todos los repositories que lo necesiten.
     */
    private val localDataSource: LocalDataSource by lazy {
        LocalDataSource(appContext)
    }

    /**
     * DataSource remoto (Apollo GraphQL) - Singleton lazy.
     *
     * Usa el ApolloClient singleton del ApolloClientProvider.
     */
    private val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(
            apolloClient = ApolloClientProvider.obtenerCliente()
        )
    }

    // Cliente OkHttpClient compartido para Retrofit
//    private val okHttpClient: OkHttpClient by lazy {
//        // Puedes agregar interceptores aquí (ej: para logging o headers de autenticación)
//        OkHttpClient.Builder().build()
//    }

    // ==================== REPOSITORIES ====================

    /**
     * Repository de sesión - Singleton lazy.
     *
     * Maneja toda la persistencia local de la sesión del usuario.
     * Depende de: LocalDataSource
     */
    val sessionRepository: SessionRepository by lazy {
        SessionRepositoryImpl(
            localDataSource = localDataSource
        )
    }

    /**
     * Repository de autenticación - Singleton lazy.
     *
     * Maneja la comunicación con el servidor para login.
     * Depende de: RemoteDataSource
     */
    val autenticacionRepository: AutenticacionRepository by lazy {
        AutenticacionRepositoryImpl(
            remoteDataSource = remoteDataSource
        )
    }

    /**
     * Repository del Perfil - Singleton lazy.
     *
     * Maneja la comunicación con el servidor para la informacion del perfil del dueño.
     * Depende de: RemoteDataSource
     */
    val perfilRepository: PerfilRepository by lazy {
        PerfilRepositoryImpl(
            remoteDataSource = remoteDataSource
        )
    }

    /**
     * Repository de Imágenes - Singleton lazy.
     *
     * Maneja la subida de fotos de perfil/producto a la API REST de FastAPI.
     * Depende de: ImageRemoteDataSource
     */
    val imageRepository: ImageRepository by lazy {
        ImageRepositoryImpl(
            imageApi = imageApi // Inyección de la dependencia
        )
    }

    // ============================== INVENTARIO ==============================

    // ==================== PRODUCTOS ====================

    /**
     * Repository de categorías - Singleton lazy.
     *
     * Maneja las operaciones CRUD de categorías del inventario.
     * Depende de: RemoteDataSource
     */
    val categoriaRepository: CategoriaRepository by lazy {
        CategoriaRepositoryImpl(
            remoteDataSource = remoteDataSource
        )
    }

    // ==================== PRODUCTOS ====================

    /**
     * Proporciona una instancia única (singleton) de ProductoRepository.
     *
     * El repositorio se crea de forma lazy (solo cuando se necesita por primera vez)
     * y se reutiliza en todas las llamadas subsecuentes.
     *
     * @return ProductoRepository - Instancia singleton del repositorio de productos
     */
    fun productoRepository(): ProductoRepository {
        return ProductoRepositoryImpl(
            remoteDataSource = remoteDataSource
        )
    }

    /**
     * Proporciona una instancia de ListarProductosUseCase.
     *
     * @return ListarProductosUseCase con el repositorio inyectado
     */
    fun listarProductosUseCase(): ListarProductosUseCase {
        return ListarProductosUseCase(
            productoRepository = productoRepository()
        )
    }

    /**
     * Proporciona una instancia de ObtenerProximoIdProductoUseCase.
     *
     * @return ObtenerProximoIdProductoUseCase con el repositorio inyectado
     */
    fun obtenerProximoIdProductoUseCase(): ObtenerProximoIdProductoUseCase {
        return ObtenerProximoIdProductoUseCase(
            productoRepository = productoRepository()
        )
    }

    /**
     * Proporciona una instancia de CrearProductoUseCase.
     *
     * @return CrearProductoUseCase con el repositorio inyectado
     */
    fun crearProductoUseCase(): CrearProductoUseCase {
        return CrearProductoUseCase(
            productoRepository = productoRepository()
        )
    }

    /**
     * Proporciona una instancia de ActualizarProductoUseCase.
     *
     * @return ActualizarProductoUseCase con el repositorio inyectado
     */
    fun actualizarProductoUseCase(): ActualizarProductoUseCase {
        return ActualizarProductoUseCase(
            productoRepository = productoRepository()
        )
    }

    /**
     * Proporciona una instancia de InterruptorVisibilidadProductoUseCase.
     *
     * @return InterruptorVisibilidadProductoUseCase con el repositorio inyectado
     */
    fun interruptorVisibilidadProductoUseCase(): InterruptorVisibilidadProductoUseCase {
        return InterruptorVisibilidadProductoUseCase(
            productoRepository = productoRepository()
        )
    }

    /**
     * Proporciona una instancia de EliminarProductoUseCase.
     *
     * @return EliminarProductoUseCase con el repositorio inyectado
     */
    fun eliminarProductoUseCase(): EliminarProductoUseCase {
        return EliminarProductoUseCase(
            productoRepository = productoRepository()
        )
    }

    /**
     * Proporciona una instancia de ProductoViewModelFactory.
     *
     * Esta factory se usa para crear el ProductoViewModel con todas
     * sus dependencias (UseCases) inyectadas.
     *
     * @return ProductoViewModelFactory configurada con todos los UseCases
     */
    fun productoViewModelFactory(): ProductoViewModelFactory {
        return ProductoViewModelFactory(
            listarProductosUseCase = listarProductosUseCase(),
            obtenerProximoIdProductoUseCase = obtenerProximoIdProductoUseCase(),
            crearProductoUseCase = crearProductoUseCase(),
            actualizarProductoUseCase = actualizarProductoUseCase(),
            interruptorVisibilidadProductoUseCase = interruptorVisibilidadProductoUseCase(),
            eliminarProductoUseCase = eliminarProductoUseCase(),
            imageRepository = imageRepository
        )
    }

    // ==================== VENTAS ====================
    // Agregar estas líneas en el archivo RepositoryProvider.kt existente
    // DESPUÉS de la sección de Productos

    /**
     * Repository de ventas - Singleton lazy.
     *
     * Maneja las operaciones de ventas del sistema.
     * Depende de: RemoteDataSource
     */
    fun ventaRepository(): VentaRepository {
        return VentaRepositoryImpl(
            remoteDataSource = remoteDataSource
        )
    }

    /**
     * Proporciona una instancia de RegistrarVentaUseCase.
     *
     * @return RegistrarVentaUseCase con el repositorio inyectado
     */
    fun registrarVentaUseCase(): RegistrarVentaUseCase {
        return RegistrarVentaUseCase(
            ventaRepository = ventaRepository()
        )
    }

    /**
     * Proporciona una instancia de ActualizarEstadoVentaUseCase.
     *
     * @return ActualizarEstadoVentaUseCase con el repositorio inyectado
     */
    fun actualizarEstadoVentaUseCase(): ActualizarEstadoVentaUseCase {
        return ActualizarEstadoVentaUseCase(
            ventaRepository = ventaRepository()
        )
    }

    /**
     * Proporciona una instancia de ListarVentasDiaUseCase.
     *
     * @return ListarVentasDiaUseCase con el repositorio inyectado
     */
    fun listarVentasDiaUseCase(): ListarVentasDiaUseCase {
        return ListarVentasDiaUseCase(
            ventaRepository = ventaRepository()
        )
    }

    /**
     * Proporciona una instancia de ObtenerDetallesVentaUseCase.
     *
     * @return ObtenerDetallesVentaUseCase con el repositorio inyectado
     */
    fun obtenerDetallesVentaUseCase(): ObtenerDetallesVentaUseCase {
        return ObtenerDetallesVentaUseCase(
            ventaRepository = ventaRepository()
        )
    }

    /**
     * Proporciona una instancia de VentaViewModelFactory.
     *
     * Esta factory se usa para crear el VentaViewModel con todas
     * sus dependencias (UseCases) inyectadas.
     *
     * @return VentaViewModelFactory configurada con todos los UseCases
     */
    fun ventaViewModelFactory(): VentaViewModelFactory {
        return VentaViewModelFactory(
            registrarVentaUseCase = registrarVentaUseCase(),
            actualizarEstadoVentaUseCase = actualizarEstadoVentaUseCase(),
            listarVentasDiaUseCase = listarVentasDiaUseCase(),
            obtenerDetallesVentaUseCase = obtenerDetallesVentaUseCase()
        )
    }

    // ==================== REPORTES ====================

    /**
     * Repository de reportes - Singleton lazy.
     */
    fun reporteRepository(): ReporteRepository {
        return ReporteRepositoryImpl(
            remoteDataSource = remoteDataSource
        )
    }

    // ==================== USE CASES DE REPORTE PRODUCTOS ====================

    fun obtenerReporteProductosHoyUseCase(): ObtenerReporteProductosHoyUseCase {
        return ObtenerReporteProductosHoyUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteProductosAyerUseCase(): ObtenerReporteProductosAyerUseCase {
        return ObtenerReporteProductosAyerUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteProductosSemanaUseCase(): ObtenerReporteProductosSemanaUseCase {
        return ObtenerReporteProductosSemanaUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteProductosMesUseCase(): ObtenerReporteProductosMesUseCase {
        return ObtenerReporteProductosMesUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteProductosAnioUseCase(): ObtenerReporteProductosAnioUseCase {
        return ObtenerReporteProductosAnioUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteProductosPersonalizableUseCase(): ObtenerReporteProductosPersonalizableUseCase {
        return ObtenerReporteProductosPersonalizableUseCase(
            reporteRepository = reporteRepository()
        )
    }

    /**
     * Factory de ReporteProductoViewModel.
     */
    fun reporteProductoViewModelFactory(): ReporteProductoViewModelFactory {
        return ReporteProductoViewModelFactory(
            obtenerReporteProductosHoyUseCase = obtenerReporteProductosHoyUseCase(),
            obtenerReporteProductosAyerUseCase = obtenerReporteProductosAyerUseCase(),
            obtenerReporteProductosSemanaUseCase = obtenerReporteProductosSemanaUseCase(),
            obtenerReporteProductosMesUseCase = obtenerReporteProductosMesUseCase(),
            obtenerReporteProductosAnioUseCase = obtenerReporteProductosAnioUseCase(),
            obtenerReporteProductosPersonalizableUseCase = obtenerReporteProductosPersonalizableUseCase()
        )
    }

    // ==================== USE CASES DE REPORTE VENTAS ====================

    fun obtenerReporteVentasHoyUseCase(): ObtenerReporteVentasHoyUseCase {
        return ObtenerReporteVentasHoyUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteVentasAyerUseCase(): ObtenerReporteVentasAyerUseCase {
        return ObtenerReporteVentasAyerUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteVentasSemanaUseCase(): ObtenerReporteVentasSemanaUseCase {
        return ObtenerReporteVentasSemanaUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteVentasMesUseCase(): ObtenerReporteVentasMesUseCase {
        return ObtenerReporteVentasMesUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteVentasAnioUseCase(): ObtenerReporteVentasAnioUseCase {
        return ObtenerReporteVentasAnioUseCase(
            reporteRepository = reporteRepository()
        )
    }

    fun obtenerReporteVentasPersonalizableUseCase(): ObtenerReporteVentasPersonalizableUseCase {
        return ObtenerReporteVentasPersonalizableUseCase(
            reporteRepository = reporteRepository()
        )
    }

    /**
     * Factory de ReporteVentasViewModel.
     */
    fun reporteVentasViewModelFactory(): ReporteVentasViewModelFactory {
        return ReporteVentasViewModelFactory(
            obtenerReporteVentasHoyUseCase = obtenerReporteVentasHoyUseCase(),
            obtenerReporteVentasAyerUseCase = obtenerReporteVentasAyerUseCase(),
            obtenerReporteVentasSemanaUseCase = obtenerReporteVentasSemanaUseCase(),
            obtenerReporteVentasMesUseCase = obtenerReporteVentasMesUseCase(),
            obtenerReporteVentasAnioUseCase = obtenerReporteVentasAnioUseCase(),
            obtenerReporteVentasPersonalizableUseCase = obtenerReporteVentasPersonalizableUseCase()
        )
    }

    // ==================== AUDITORÍA ====================
    /**
     * Repository de auditoría - Singleton lazy.
     */
    fun auditoriaRepository(): AuditoriaRepository {
        return AuditoriaRepositoryImpl(
            remoteDataSource = remoteDataSource
        )
    }

    /**
     * Proporciona una instancia de ObtenerAccionesDuenoUseCase.
     */
    fun obtenerAccionesDuenoUseCase(): ObtenerAccionesDuenoUseCase {
        return ObtenerAccionesDuenoUseCase(
            auditoriaRepository = auditoriaRepository()
        )
    }

    // ==================== USE CASES - PERFIL ====================

    /**
     * UseCase para obtener los datos del dueño.
     */
    fun obtenerDuenoUseCase(): ObtenerDuenoUseCase {
        return ObtenerDuenoUseCase(
            perfilRepository = perfilRepository
        )
    }

    /**
     * UseCase para actualizar el perfil del dueño.
     */
    fun actualizarDuenoUseCase(): ActualizarDuenoUseCase {
        return ActualizarDuenoUseCase(
            perfilRepository = perfilRepository,
            sessionRepository = sessionRepository
        )
    }

    /**
     * UseCase para eliminar el perfil del dueño.
     */
    fun eliminarDuenoUseCase(): EliminarDuenoUseCase {
        return EliminarDuenoUseCase(
            perfilRepository = perfilRepository,
            sessionRepository = sessionRepository
        )
    }

    // ==================== USE CASES - CATEGORÍAS ====================

    fun listarCategoriasUseCase(): ListarCategoriasUseCase {
        return ListarCategoriasUseCase(
            categoriaRepository = categoriaRepository
        )
    }

    fun crearCategoriaUseCase(): CrearCategoriaUseCase {
        return CrearCategoriaUseCase(
            categoriaRepository = categoriaRepository
        )
    }

    fun modificarCategoriaUseCase(): ModificarCategoriaUseCase {
        return ModificarCategoriaUseCase(
            categoriaRepository = categoriaRepository
        )
    }

    fun eliminarCategoriaUseCase(): EliminarCategoriaUseCase {
        return EliminarCategoriaUseCase(
            categoriaRepository = categoriaRepository
        )
    }


    /**
     * Factory de AuditoriaViewModel.
     */
    fun auditoriaViewModelFactory(): AuditoriaViewModelFactory {
        return AuditoriaViewModelFactory(
            obtenerAccionesDuenoUseCase = obtenerAccionesDuenoUseCase()
        )
    }

    // ========================================================================
    // 🔥 NUEVO: VIEWMODEL FACTORIES CENTRALIZADAS
    // ========================================================================
    // Estas factories se crean bajo demanda para evitar inicializaciones innecesarias

    /**
     * Factory de ProfileViewModel.
     *
     * Centraliza la creación del ViewModel de perfil con todas sus dependencias.
     */
    fun profileViewModelFactory(): ProfileViewModelFactory {
        return ProfileViewModelFactory(
            obtenerDuenoUseCase = obtenerDuenoUseCase()
        )
    }

    /**
     * Factory de EditProfileViewModel.
     */
    fun editProfileViewModelFactory(): EditProfileViewModelFactory {
        return EditProfileViewModelFactory(
            obtenerDuenoUseCase = obtenerDuenoUseCase(),
            actualizarDuenoUseCase = actualizarDuenoUseCase(),
            imageRepository = imageRepository
        )
    }

    /**
     * Factory de DeleteProfileViewModel.
     */
    fun deleteProfileViewModelFactory(): DeleteProfileViewModelFactory {
        return DeleteProfileViewModelFactory(
            eliminarDuenoUseCase = eliminarDuenoUseCase()
        )
    }

    /**
     * Factory de CategoriaViewModel.
     */
    fun categoriaViewModelFactory(): CategoriaViewModelFactory {
        return CategoriaViewModelFactory(
            listarCategoriasUseCase = listarCategoriasUseCase(),
            crearCategoriaUseCase = crearCategoriaUseCase(),
            modificarCategoriaUseCase = modificarCategoriaUseCase(),
            eliminarCategoriaUseCase = eliminarCategoriaUseCase()
        )
    }

    // ==================== COMPANION OBJECT (SINGLETON) ====================

    companion object {
        /**
         * Instancia única del RepositoryProvider (Singleton).
         *
         * Se inicializa cuando se llama por primera vez a getInstance().
         * @Volatile asegura visibilidad entre threads.
         */
        @Volatile
        private var instance: RepositoryProvider? = null

        /**
         * Obtiene la instancia singleton del RepositoryProvider.
         *
         * Usa el patrón Double-Checked Locking para thread safety.
         *
         * @param context Contexto de Android (puede ser Activity o Application)
         * @return RepositoryProvider - La instancia singleton
         */
        fun getInstance(context: Context): RepositoryProvider {
            // Primera verificación sin sincronización (rápida)
            return instance ?: synchronized(this) {
                // Segunda verificación con sincronización (thread-safe)
                instance ?: RepositoryProvider(context).also {
                    instance = it
                }
            }
        }

        /**
         * Limpia la instancia del provider (útil para testing).
         *
         * En producción NO deberías necesitar llamar esto.
         * Solo úsalo en tests unitarios para resetear el estado.
         */
        fun clearInstance() {
            synchronized(this) {
                instance = null
            }
        }
    }
}